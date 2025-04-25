package cz.fi.muni.pa165.data.messaging;

import java.math.BigDecimal;

public record TeamBudgetMessageDto(Long teamId, BigDecimal initialBudgetAmount) {
}
