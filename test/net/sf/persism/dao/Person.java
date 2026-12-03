package net.sf.persism.dao;

import net.sf.persism.annotations.ConstructorProperties;
import net.sf.persism.annotations.Table;

@Table("People")
public value class Person {
    private Integer id;
    private String name;
    private int motherId;
    private int fatherId;

    @ConstructorProperties({"id", "name", "motherId", "fatherId"})
    public Person(Integer id, String name, int motherId, int fatherId) {
        this.id = id;
        this.name = name;
        this.motherId = motherId;
        this.fatherId = fatherId;
    }

    public Person(String name) {
        this.name = name;
        this.id = null;
        this.motherId = 0;
        this.fatherId = 0;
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
        return "Person{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", motherId=" + motherId +
                ", fatherId=" + fatherId +
                '}';
    }
}
