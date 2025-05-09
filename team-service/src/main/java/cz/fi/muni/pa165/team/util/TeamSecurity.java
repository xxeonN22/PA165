package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.exceptions.ResourceNotOwnedException;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.service.UserServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamSecurity {
    private final TeamRepository teamRepository;
    private final UserServiceClient userServiceClient;

    /**
     * Returns {@code true} if the currently authenticated user is the owner of the team.
     */
    public boolean isOwner(Long teamId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream().map(x-> x.getAuthority()).toList().contains("SCOPE_test_2");
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        if (isAdmin) {
            return true;
        }

        String email = auth.getName();
        if (email == null) {
            return false;
        }
        var userResponse = userServiceClient.getUserByEmail(email);
        if (userResponse == null || userResponse.getData() == null) {
            return false;
        }

        boolean isOwner = Objects.equals(userResponse.getData().getId(), teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("Team not found"))
                .getManagerId());

        if (!isOwner) {
            log.warn("[TeamSecurity] User {} is not the owner of team {}", email, teamId);
            throw new ResourceNotOwnedException("User is not the owner of the team");
        }
        return isOwner;
    }
}
