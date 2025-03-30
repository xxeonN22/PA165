package cz.fi.muni.pa165.finance.data.model;

import java.util.Objects;
import java.util.UUID;

import static org.apache.tomcat.util.net.openssl.OpenSSLStatus.getName;

public class Team {

    private UUID id;
    private Float budget;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Float getBudget() {
        return budget;
    }

    public void setBudget(Float budget) {
        this.budget = budget;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team team)) return false;
        return Objects.equals(getId(), team.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName());
    }

    @Override
    public String toString() {
        return "Team{" +
                "id=" + id +
                ", budget=" + budget +
                '}';
    }

}

