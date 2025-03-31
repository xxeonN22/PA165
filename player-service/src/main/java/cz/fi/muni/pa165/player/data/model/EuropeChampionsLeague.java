package cz.fi.muni.pa165.player.data.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
public class EuropeChampionsLeague implements Serializable {

    private UUID id;
    private String name;
    private String country;
    private List<Team> teams;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EuropeChampionsLeague that)) return false;
        return Objects.equals(getName(), that.getName()) &&
                Objects.equals(getCountry(), that.getCountry());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getCountry());
    }

    @Override
    public String toString() {
        return "EuropeChampionsLeague{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", country='" + country + '\'' +
                ", teams=" + (teams != null ? teams.size() : 0) +
                '}';
    }
}