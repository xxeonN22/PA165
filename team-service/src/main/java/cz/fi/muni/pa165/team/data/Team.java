package cz.fi.muni.pa165.team.data;

import cz.fi.muni.pa165.data.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "teams")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
public class Team extends BaseEntity implements Serializable {

    @Column(nullable = false)
    private String name;

    @Column(name = "budget_id")
    private Long budgetId;

    @Column(name = "manager_id", nullable = false)
    private Long managerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id")
    @ToString.Exclude
    private EuropeChampionsLeague league;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Team team)) return false;
        return Objects.equals(getName(), team.getName()) &&
                Objects.equals(getManagerId(), team.getManagerId()) &&
                Objects.equals(getLeague(), team.getLeague());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getManagerId(), getLeague());
    }
}