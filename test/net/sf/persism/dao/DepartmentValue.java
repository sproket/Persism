package net.sf.persism.dao;

import net.sf.persism.annotations.Column;
import net.sf.persism.annotations.ConstructorProperties;
import net.sf.persism.annotations.Table;

@Table("DEPARTMENTS")
public final value class DepartmentValue {
    @Column(primary = true)
    private Integer id;
    private String name;
    private Boolean active;

    // outside of constructor API because of Converted To Record hint by IntelliJ
    private boolean noItCantBeConvertedToRecord = false;

    @ConstructorProperties({"id", "name", "active"})
    public DepartmentValue(Integer id, String name, Boolean active) {
        this.id = id;
        this.name = name;
        this.active = active;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Boolean getActive() {
        return active;
    }

    @Override
    public String toString() {
        return "DepartmentValue{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", active=" + active +
                '}';
    }
}
