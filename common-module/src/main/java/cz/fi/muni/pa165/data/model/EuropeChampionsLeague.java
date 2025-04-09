package cz.fi.muni.pa165.data.model;

import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
public class EuropeChampionsLeague implements Serializable {

    private Long id;

    private String name;

    private String country;

    private List<Team> teams;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EuropeChampionsLeague that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getCountry(), that.getCountry());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getCountry());
    }
}