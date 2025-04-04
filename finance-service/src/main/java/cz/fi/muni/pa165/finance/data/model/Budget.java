package cz.fi.muni.pa165.finance.data.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Budget {

    private UUID id;
    private BigDecimal amount;

    public Budget() {
    }

    public Budget(UUID id, BigDecimal amount) {
        this.id = id;
        this.amount = amount;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Budget budget)) return false;
        return Objects.equals(getId(), budget.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", budget=" + amount +
                '}';
    }

}

