package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.data.messaging.TeamBudgetAckDto;
import cz.fi.muni.pa165.data.messaging.TeamBudgetMessageDto;
import cz.fi.muni.pa165.team.config.JmsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamBudgetMessageProducer {

    private final JmsTemplate jmsTemplate;
    private final TeamService teamService;

    /**
     * Send a team budget creation message to the queue
     *
     * @param teamBudgetMessageDto the message to send
     */
    public void sendTeamBudgetMessage(TeamBudgetMessageDto teamBudgetMessageDto) {
        log.info("[TeamBudgetMessageProducer] Sending team budget message for team: {}", teamBudgetMessageDto.teamId());
        jmsTemplate.convertAndSend(JmsConfig.TEAM_BUDGET_QUEUE, teamBudgetMessageDto);
        log.info("[TeamBudgetMessageProducer] Message sent successfully for team: {}", teamBudgetMessageDto.teamId());
    }

    /**
     * JMS listener that processes budget creation acknowledgements received
     * from the finance-service. It assigns the newly created budget ID to the corresponding team.
     *
     * @param ackDto the acknowledgement DTO containing the team ID and assigned budget ID
     */
    @JmsListener(destination = JmsConfig.TEAM_BUDGET_ACK_QUEUE)
    public void processAcknowledgement(TeamBudgetAckDto ackDto) {
        log.info("[TeamBudgetMessageProducer] Received acknowledgement for team: {}", ackDto.teamId());
        teamService.assignBudget(ackDto.teamId(), ackDto.budgetId());
    }
} 