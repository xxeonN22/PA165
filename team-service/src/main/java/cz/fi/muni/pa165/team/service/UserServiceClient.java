package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for communication with the User Service.
 * Provides access to user-related operations via REST.
 */
@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {

    /**
     * Retrieves user details by their unique ID.
     *
     * @param userId the UUID of the user
     * @return an {@link ApiResponseDto} containing the user's data
     */
    @GetMapping("/users/{id}")
    ApiResponseDto<UserResponseDto> getUserById(@PathVariable("id") UUID userId);
}