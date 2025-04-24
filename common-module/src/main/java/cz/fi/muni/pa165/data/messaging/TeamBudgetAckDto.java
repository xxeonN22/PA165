package cz.fi.muni.pa165.data.messaging;

import java.io.Serializable;


public record TeamBudgetAckDto(Long teamId, Long budgetId) implements Serializable {
}
