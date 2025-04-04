package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamDetailResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for communication with the Team Service.
 * Provides access to detailed team information.
 */
@FeignClient(name = "team-service", url = "${team.service.url}")
public interface TeamServiceClient {

    /**
     * Retrieves detailed information about a team by its ID.
     *
     * @param teamId the UUID of the team
     * @return an {@link ApiResponseDto} containing the full team details
     */
    @GetMapping("/teams/{teamId}")
    ApiResponseDto<TeamDetailResponseDto> getTeamById(@PathVariable("teamId") UUID teamId);
}