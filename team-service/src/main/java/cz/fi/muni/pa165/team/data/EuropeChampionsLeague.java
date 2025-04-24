package cz.fi.muni.pa165.team.data;

import cz.fi.muni.pa165.data.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Entity
@Table(name = "europe_champions_leagues")
public class EuropeChampionsLeague extends BaseEntity implements Serializable {

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String country;

    @OneToMany(mappedBy = "league", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    private Set<Team> teams;

    public boolean equals(Object o) {
        if (!(o instanceof EuropeChampionsLeague that)) return false;
        return Objects.equals(getName(), that.getName());
    }

    public int hashCode() {
        return Objects.hashCode(getName());
    }
}