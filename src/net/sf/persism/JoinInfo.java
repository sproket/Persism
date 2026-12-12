package net.sf.persism;

import net.sf.persism.annotations.Join;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

final class JoinInfo {

    static final List<JoinInfo> joinInfos = new CopyOnWriteArrayList<>();

    private String[] parentPropertyNames;
    private String[] childPropertyNames;
    private List<PropertyInfo> parentProperties;
    private List<PropertyInfo> childProperties;
    private Class<?> parentClass;
    private Class<?> childClass;
    private final PropertyInfo joinProperty;
    private final boolean caseSensitive;
    private final boolean parentIsACollection;
    private boolean reversed = false;

    private JoinInfo(JoinInfo other) {
        parentPropertyNames = other.parentPropertyNames;
        childPropertyNames = other.childPropertyNames;
        parentProperties = other.parentProperties;
        childProperties = other.childProperties;
        parentClass = other.parentClass;
        childClass = other.childClass;
        joinProperty = other.joinProperty;
        caseSensitive = other.caseSensitive;
        parentIsACollection = other.parentIsACollection;
        reversed = other.reversed;
    }

    // note parent may be a POJO or a list of POJOs
    private JoinInfo(Join joinAnnotation, PropertyInfo joinProperty, Object parent, Class<?> parentClass) {
        this.joinProperty = joinProperty;
        parentPropertyNames = joinAnnotation.onProperties().split(",");
        childPropertyNames = joinAnnotation.toProperties().split(",");
        if (parentPropertyNames.length != childPropertyNames.length) {
            throw new PersismException(Message.PropertyCountMismatchForJoin.message(parentClass, joinAnnotation.onProperties(), joinAnnotation.toProperties()));
        }
        Util.trimArray(parentPropertyNames);
        Util.trimArray(childPropertyNames);

        caseSensitive = joinAnnotation.caseSensitive();

        childClass = joinAnnotation.to();
        this.parentClass = parentClass;

        parentIsACollection = Collection.class.isAssignableFrom(parent.getClass());

        parentProperties = new ArrayList<>(parentPropertyNames.length);
        childProperties = new ArrayList<>(childPropertyNames.length);

        for (int j = 0; j < parentPropertyNames.length; j++) {
            String prop = parentPropertyNames[j];
            var opt = MetaData.getPropertyInfo(parentClass).stream().filter(p -> p.propertyName.equalsIgnoreCase(prop)).findFirst();
            if (opt.isPresent()) {
                parentProperties.add(opt.get());
                parentPropertyNames[j] = opt.get().propertyName; // ensure names match exact
            } else {
                throw new PersismException(Message.PropertyNotFoundForJoin.message(prop, parentClass));
            }
        }

        for (int j = 0; j < childPropertyNames.length; j++) {
            String prop = childPropertyNames[j];
            var opt = MetaData.getPropertyInfo(childClass).stream().filter(p -> p.propertyName.equalsIgnoreCase(prop)).findFirst();
            if (opt.isPresent()) {
                childProperties.add(opt.get());
                childPropertyNames[j] = opt.get().propertyName; // ensure names match exact
            } else {
                throw new PersismException(Message.PropertyNotFoundForJoin.message(prop, childClass));
            }
        }
    }

    public JoinInfo swapParentAndChild() {
        JoinInfo info = new JoinInfo(this);

        String[] tmpPropertyNames = info.parentPropertyNames;
        info.parentPropertyNames = info.childPropertyNames;
        info.childPropertyNames = tmpPropertyNames;

        List<PropertyInfo> tmpProperties = info.parentProperties;
        info.parentProperties = info.childProperties;
        info.childProperties = tmpProperties;

        Class<?> tmpClass = info.parentClass;
        info.parentClass = info.childClass;
        info.childClass = tmpClass;

        info.reversed = true;
        return info;
    }

    public static JoinInfo getInstance(Join joinAnnotation, PropertyInfo joinProperty, Object parent, Class<?> parentClass) {
//        if (true) {
//            return new JoinInfo(joinAnnotation, joinProperty, parent, parentClass);
//        }
        JoinInfo foundInfo = null;
        for (JoinInfo joinInfo : joinInfos) {
            if (joinInfo.joinProperty().equals(joinProperty) && joinInfo.parentClass().equals(parentClass)) {
                if (Collection.class.isAssignableFrom(parent.getClass())) {
                    if (joinInfo.parentIsACollection()) {
                        foundInfo = joinInfo;
                        break;
                    }
                } else {
                    if (!joinInfo.parentIsACollection()) {
                        foundInfo = joinInfo;
                        break;
                    }
                }
            }
        }

        if (foundInfo != null) {
            return foundInfo;
        } else {
            JoinInfo joinInfo = new JoinInfo(joinAnnotation, joinProperty, parent, parentClass);
            joinInfos.add(joinInfo);
            return joinInfo;
        }
    }


    public String[] parentPropertyNames() {
        return parentPropertyNames;
    }

    public String[] childPropertyNames() {
        return childPropertyNames;
    }

    public List<PropertyInfo> parentProperties() {
        return parentProperties;
    }

    public List<PropertyInfo> childProperties() {
        return childProperties;
    }

    public Class<?> parentClass() {
        return parentClass;
    }

    public Class<?> childClass() {
        return childClass;
    }

    public boolean caseSensitive() {
        return caseSensitive;
    }

    public boolean parentIsACollection() {
        return parentIsACollection;
    }

    public PropertyInfo joinProperty() {
        return joinProperty;
    }

    public boolean reversed() {
        return reversed;
    }

    @Override
    public String toString() {
        return "" +
                "Parent property name(s)=" + Arrays.toString(parentPropertyNames) +
                ", Child property name(s)=" + Arrays.toString(childPropertyNames) +
                ", Parent class=" + parentClass.getSimpleName() +
                ", Child class=" + childClass.getSimpleName() +
                ", Join property name=" + joinProperty.propertyName +
                ", Is parent a query?=" + parentIsACollection +
                ", Is reversed?=" + reversed +
                '}';
    }
}
