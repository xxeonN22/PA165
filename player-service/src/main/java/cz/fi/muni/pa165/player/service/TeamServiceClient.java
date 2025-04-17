package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamDetailResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for communication with the Team Service.
 * Provide method to retrieve team.
 */
@FeignClient(name = "team-service", url = "${team.service.url}")
public interface TeamServiceClient {

    /**
     * Retrieves team by id.
     *
     * @param teamId the ID of the team
     * @return an {@link ApiResponseDto} containing a team with given id
     */
    @GetMapping("/teams/{teamId}")
    ApiResponseDto<TeamDetailResponseDto> getTeamById(@PathVariable("teamId") Long teamId);
}