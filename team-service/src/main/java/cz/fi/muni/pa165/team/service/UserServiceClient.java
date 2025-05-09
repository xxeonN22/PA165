package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for communication with the User Service.
 * Provides access to user-related operations via REST.
 */
@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {

    /**
     * Retrieves user details by their unique ID.
     *
     * @param userId the ID of the user
     * @return an {@link ApiResponseDto} containing the user's data
     */
    @GetMapping("/managers/by-id/{id}")
    ApiResponseDto<ManagerResponseDto> getUserById(@PathVariable("id") Long userId);

    /**
     * Retrieves user details by their unique email.
     *
     * @param email the email of the user
     * @return an {@link ApiResponseDto} containing the user's data
     */
    @GetMapping("/managers/by-email/{email}")
    ApiResponseDto<ManagerResponseDto> getUserByEmail(@PathVariable("email") String email);
}