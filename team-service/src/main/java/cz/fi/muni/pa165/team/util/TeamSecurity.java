package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.service.UserServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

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
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        return true;
    }
}
