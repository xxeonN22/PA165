package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.data.messaging.TeamBudgetAckDto;
import cz.fi.muni.pa165.data.messaging.TeamBudgetMessageDto;
import cz.fi.muni.pa165.finance.config.JmsConfig;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.mappers.BudgetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamBudgetMessageConsumer {

    private final BudgetService budgetService;
    private final BudgetMapper budgetMapper;
    private final JmsTemplate jmsTemplate;


    /**
     * Process incoming team budget messages and creates budget for the team
     */
    @JmsListener(destination = JmsConfig.TEAM_BUDGET_QUEUE)
    public void processTeamBudgetMessage(TeamBudgetMessageDto messageDto) {
        if (budgetService.teamHasBudget(messageDto.teamId())) {
            Budget budget = budgetService.findByTeamId(messageDto.teamId());
            log.warn("[TeamBudgetConsumer] Team {} already has a budget, skipping creation", messageDto.teamId());
            jmsTemplate.convertAndSend(JmsConfig.TEAM_BUDGET_ACK_QUEUE, new TeamBudgetAckDto(messageDto.teamId(), budget.getId()));
            return;
        }
        Budget budget = budgetService.create(budgetMapper.toEntity(messageDto));
        log.info("[TeamBudgetConsumer] Created budget for team: {}", budget.getTeamId());
        jmsTemplate.convertAndSend(JmsConfig.TEAM_BUDGET_ACK_QUEUE, new TeamBudgetAckDto(messageDto.teamId(), budget.getId()));
    }
}