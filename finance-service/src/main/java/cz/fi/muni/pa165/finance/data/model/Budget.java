package cz.fi.muni.pa165.finance.data.model;

import cz.fi.muni.pa165.data.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Entity
@Table(name = "budgets")
public class Budget extends BaseEntity implements Serializable {

    @Column(name = "team_id", nullable = false, unique = true)
    private Long teamId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Budget budget)) return false;
        return Objects.equals(getTeamId(), budget.getTeamId()) && Objects.equals(getAmount(), budget.getAmount());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTeamId(), getAmount());
    }
}