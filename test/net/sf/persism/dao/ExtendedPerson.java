package net.sf.persism.dao;

import net.sf.persism.annotations.Join;
import net.sf.persism.annotations.NotColumn;
import net.sf.persism.annotations.Table;

import java.util.List;

@Table("People")
public final class ExtendedPerson {
    private Integer id;
    private String name;
    private int motherId;
    private int fatherId;


    @Join(to = Person.class, onProperties = "motherId", toProperties = "id")
    private Person mother;

    @Join(to = Person.class, onProperties = "fatherId", toProperties = "id")
    private Person father;

    @NotColumn
    private List<ExtendedPerson> siblings;

    @NotColumn
    private List<ExtendedPerson> cousins;

    public Person getMother() {
        return mother;
    }

    public Person getFather() {
        return father;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMotherId() {
        return motherId;
    }

    public int getFatherId() {
        return fatherId;
    }

    @Override
    public String toString() {
        return "ExtendedPerson{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", mother=" + mother +
                ", father=" + father +
                '}';
    }
}
