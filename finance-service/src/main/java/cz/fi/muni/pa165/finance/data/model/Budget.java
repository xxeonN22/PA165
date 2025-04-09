package cz.fi.muni.pa165.finance.data.model;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Budget implements Serializable {

    private Long id;

    private Long teamId;

    private Float amount;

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