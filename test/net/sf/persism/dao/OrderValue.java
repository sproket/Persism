package net.sf.persism.dao;

import net.sf.persism.annotations.ConstructorProperties;
import net.sf.persism.annotations.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

// value classes make no sense to use Persistable
@Table("Orders")
public value class OrderValue {

    private long id;
    private String name;
    private LocalDate created;
    private String customerId;
    private LocalDateTime datePaid;

    private Boolean paid; // this has an Is and a Get method
    private boolean prepaid; // should map to Prepaid
    private boolean isCollect; // should map to IsCollect - IS
    private boolean isCancelled; // Should map to IsCancelled

    // value class this is always final can't have a partial immutable class
    public boolean something = true;

    @ConstructorProperties({"id", "name", "created", "customerId", "datePaid", "paid", "prepaid", "isCollect", "isCancelled"})
    public OrderValue(long id, String name, LocalDate created, String customerId, LocalDateTime datePaid, Boolean paid, boolean prepaid, boolean isCollect, boolean isCancelled) {
        this.id = id;
        this.name = name;
        this.created = created;
        this.customerId = customerId;
        this.datePaid = datePaid;
        this.paid = paid;
        this.prepaid = prepaid;
        this.isCollect = isCollect;
        this.isCancelled = isCancelled;
    }

    public OrderValue(OrderValue that) {
        this.id = that.id;
        this.name = that.name;
        this.created = that.created;
        this.customerId = that.customerId;
        this.datePaid = that.datePaid;
        this.paid = that.paid;
        this.prepaid = that.prepaid;
        this.isCollect = that.isCollect;
        this.isCancelled = that.isCancelled;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getCreated() {
        return created;
    }

    public String getCustomerId() {
        return customerId;
    }

    public LocalDateTime getDatePaid() {
        return datePaid;
    }

    public Boolean getPaid() {
        return paid;
    }

    public boolean isPrepaid() {
        return prepaid;
    }

    public boolean isCollect() {
        return isCollect;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    // Compare LocalDateTime to SECONDS precision TODO THIS WILL NPE on a null datePaid!
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof OrderValue that)) return false;
        return id == that.id && prepaid == that.prepaid && isCollect == that.isCollect && isCancelled == that.isCancelled && something == that.something &&
                Objects.equals(name, that.name) && Objects.equals(created, that.created) && Objects.equals(customerId, that.customerId) &&
                Objects.equals(datePaid.truncatedTo(ChronoUnit.SECONDS), that.datePaid.truncatedTo(ChronoUnit.SECONDS)) && Objects.equals(paid, that.paid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, created, customerId, datePaid.truncatedTo(ChronoUnit.SECONDS), paid, prepaid, isCollect, isCancelled, something);
    }

    @Override
    public String toString() {
        return "OrderValue{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", created=" + created +
                ", customerId='" + customerId + '\'' +
                ", datePaid=" + datePaid.truncatedTo(ChronoUnit.SECONDS) +
                ", paid=" + paid +
                ", prepaid=" + prepaid +
                ", isCollect=" + isCollect +
                ", isCancelled=" + isCancelled +
                ", something=" + something +
                '}';
    }
}
