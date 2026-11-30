package net.sf.persism;

import net.sf.persism.annotations.ConstructorProperties;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Parameter;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static net.sf.persism.Util.listEqualsIgnoreOrder;

final class Preinitializer<T> {

    private static final Log log = Log.getLogger(Preinitializer.class);

    private final Map<String, PropertyInfo> propertyInfoByConstructorOrder;
    private final Constructor<T> constructor;
    private final Map<String, Integer> ordinals;

    public static <T> Preinitializer<T> getInstance(Class<T> objectClass, Map<String, PropertyInfo> properties, ResultSetMetaData rsmd) throws SQLException {
        // IF cache ordinals and propertyInfoByConstructorOrder need to be reset
        return new Preinitializer<T>(objectClass, properties, rsmd);
    }

    private Preinitializer(Class<T> objectClass, Map<String, PropertyInfo> properties, ResultSetMetaData rsmd) throws SQLException {
        // resultset may not have columns in the proper order
        // resultset may not have all columns
        // get column order based on which properties are found
        // get matching constructor

        List<String> propertyNames = new ArrayList<>(properties.values().stream().map(propertyInfo -> propertyInfo.propertyName).toList());
        Constructor<T> selectedConstructor = findConstructor(objectClass, propertyNames);
        // log.warn("property names? " + propertyNames);

        // now re-arrange by property order
        propertyInfoByConstructorOrder = new LinkedHashMap<>(selectedConstructor.getParameterCount());
        for (String paramName : propertyNames) {
            for (String col : properties.keySet()) {
                if (paramName.equals(properties.get(col).field.getName())) {
                    propertyInfoByConstructorOrder.put(col, properties.get(col));
                }
            }
        }

        List<Class<?>> constructorTypes = new ArrayList<>(12);
        // put into ordinals the order to read from to match the constructor
        ordinals = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (int j = 1; j <= rsmd.getColumnCount(); j++) {
            ordinals.put(rsmd.getColumnLabel(j), j);
        }

        for (String col : propertyInfoByConstructorOrder.keySet()) {
            if (ordinals.containsKey(col)) {
                constructorTypes.add(propertyInfoByConstructorOrder.get(col).field.getType());
            } else {
                // can happen if a user manually constructs the SQL and misses a column
                throw new PersismException(Message.ReadRecordColumnNotFound.message(objectClass, col));
            }
        }

        try {
            constructor = objectClass.getConstructor(constructorTypes.toArray(new Class<?>[0]));
            assert constructor.equals(selectedConstructor);
        } catch (NoSuchMethodException e) {
            throw new PersismException(Message.ReadRecordCouldNotInstantiate.message(objectClass, constructorTypes));
        }
    }

    private Constructor<T> findConstructor(Class<T> objectClass, List<String> propertyNames) {

        //noinspection unchecked
        Constructor<T>[] constructors = (Constructor<T>[]) objectClass.getConstructors();
        Constructor<T> selectedConstructor = null;

        for (Constructor<T> constructor : constructors) {
            // Check with canonical or maybe -parameters
            List<String> parameterNames = Arrays.stream(constructor.getParameters()).
                    map(Parameter::getName).collect(Collectors.toList());

            // why don't I just use the parameterNames instead of modifying property list?
            if (listEqualsIgnoreOrder(propertyNames, parameterNames)) {
                // re-arrange the propertyNames to match parameterNames
                propertyNames.clear();
                propertyNames.addAll(parameterNames);
                selectedConstructor = constructor;
                log.debug(objectClass.getName() + " root constructor found ", new Throwable(""));
                break;
            }

            // Check with ConstructorProperties
            parameterNames = getConstructorPropertyNames(constructor);
            if (listEqualsIgnoreOrder(propertyNames, parameterNames)) {
                log.debug(objectClass.getName() + " ConstructorProperties found " + parameterNames, new Throwable(""));
                // re-arrange the propertyNames to match parameterNames
                propertyNames.clear();
                propertyNames.addAll(parameterNames);
                selectedConstructor = constructor;
                break;
            }
        }

        if (selectedConstructor == null) {
            throw new PersismException(Message.CouldNotFindConstructorForRecord.message(objectClass.getName(), propertyNames));
        }
        return selectedConstructor;

    }

    // Check our annotation and if not found check if an annotation has the same name (which would be Desktop version)
    private List<String> getConstructorPropertyNames(Constructor<T> constructor) {
        ConstructorProperties constructorProperties = constructor.getAnnotation(ConstructorProperties.class);
        if (constructorProperties != null) {
            return Arrays.asList(constructorProperties.value());
        }

        for (Annotation annotation : constructor.getAnnotations()) {
            if (annotation.annotationType().getSimpleName().equals("ConstructorProperties")) {
                try {

                    var method = annotation.annotationType().getDeclaredMethod("value");
                    Object value = method.invoke(annotation);
                    return Arrays.asList((String[]) value);

                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return Collections.emptyList();
    }

    public Map<String, PropertyInfo> propertyInfoByConstructorOrder() {
        return propertyInfoByConstructorOrder;
    }

    public Constructor<T> constructor() {
        return constructor;
    }

    public Map<String, Integer> ordinals() {
        return ordinals;
    }

}
