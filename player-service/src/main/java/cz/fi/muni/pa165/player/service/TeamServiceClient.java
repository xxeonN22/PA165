package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamDetailResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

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

    /**
     * Retrieves simple team info by ID.
     *
     * @param teamId the ID of the team
     * @return an {@link ApiResponseDto} containing a simple team response
     */
    @GetMapping("/teams/{teamId}/simple")
    ApiResponseDto<TeamSimpleResponseDto> getSimpleTeamById(@PathVariable("teamId") Long teamId);

    /**
     * Retrieves simple information for multiple teams by their IDs.
     *
     * @param ids the list of team IDs
     * @return an {@link ApiResponseDto} containing the list of simple team infos
     */
    @GetMapping("/teams/by-ids")
    ApiResponseDto<List<TeamSimpleResponseDto>> getTeamsByIds(@RequestParam("ids") List<Long> ids);
}