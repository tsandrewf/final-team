package ru.jabki.final_team.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ru.jabki.final_team.model.Team;
import ru.jabki.final_team.model.TeamResponse;
import ru.jabki.final_team.model.TeamUser;
import ru.jabki.final_team.repository.TeamRepository;
import ru.jabki.final_team.exception.TeamException;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private ExternalUserService externalUserService;

    @Secured("ROLE_MANAGER")
    @Transactional(rollbackFor = Exception.class)
    public TeamResponse create(final Team team) {
        validate(team);
        return teamRepository.insert(team);
    }

    @Secured("ROLE_MANAGER")
    @Transactional(rollbackFor = Exception.class)
    public TeamResponse addUser(final TeamUser teamUser) {
        return teamRepository.addTeamUser(teamUser);
    }

    @Secured("ROLE_MANAGER")
    @Transactional(rollbackFor = Exception.class)
    public void delete(final TeamUser teamUser) {
        teamRepository.deleteTeamUser(teamUser);
    }

    @Transactional(readOnly = true)
    public List<Long> getTeamUsers(final long id) {
        return teamRepository.getTeamUsers(id);
    }

    private void validate(final Team team) {
        if (team == null) {
            throw new TeamException("Команда не задана");
        }
        if (!StringUtils.hasText(team.getTitle())) {
            throw new TeamException("Заголовок команды не задан");
        }
        if (!StringUtils.hasText(team.getDescription())) {
            throw new TeamException("Описание команды не задано");
        }

        if (!Objects.equals(externalUserService.getUserRole(team.getOwnerId()), "MANAGER")) {
            throw new TeamException("Только менеджер может быть владельцем команды");
        }
    }
}
