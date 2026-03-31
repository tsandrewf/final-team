package ru.jabki.final_team.repository;

import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.jabki.final_team.exception.BadRequestException;
import ru.jabki.final_team.model.Team;
import ru.jabki.final_team.model.TeamResponse;
import ru.jabki.final_team.model.TeamUser;

import java.util.List;

@Repository
@AllArgsConstructor
public class TeamRepository {

    private static final String INSERT = """
            INSERT INTO final_team.team (title, description, owner_id)
            VALUES (:title, :description, :owner_id)
            RETURNING *;
            """;

    private static final String SELECT_TEAM_USERS = """
            SELECT tu.user_id
            FROM final_team.team t
            LEFT JOIN final_team.team_user tu ON tu.team_id = t.id
            WHERE t.id = :team_id;
            """;

    private static final String INSERT_TEAM_USER = """
            INSERT INTO final_team.team_user (team_id, user_id)
            VALUES (:team_id, :user_id);
            """;

    private static final String SELECT = """
            SELECT *
            FROM final_team.team
            WHERE id = :id;
            """;

    private static final String RETURN_USER_TO_TEAM = """
            UPDATE final_team.team_user
            SET deleted_at = NULL
            WHERE team_id = :team_id
              AND user_id = :user_id
              AND deleted_at IS NOT NULL;
            """;

    private static final String DELETE_TEAM_USER = """
            UPDATE final_team.team_user
            SET deleted_at = now()
            WHERE team_id = :team_id
              AND user_id = :user_id
              AND deleted_at IS NULL;
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final TeamResponseMapper teamResponseMapper;

    public TeamResponse insert(final Team team) {
        try {
            TeamResponse teamResponse = jdbcTemplate.queryForObject(INSERT, teamToSql(team), teamResponseMapper);

            if (teamResponse != null) {
                teamResponse.setUsers(jdbcTemplate.query(SELECT_TEAM_USERS, new MapSqlParameterSource("team_id", teamResponse.getId()), (rs, rowNum) -> rs.getLong("user_id")));
            }

            return teamResponse;
        } catch (DuplicateKeyException e) {
            throw new BadRequestException(String.format("Команда '%s' уже существует", team.getTitle()));
        }
    }

    public TeamResponse addTeamUser(final TeamUser teamUser) {
        if (jdbcTemplate.update(RETURN_USER_TO_TEAM, teamUserToSql(teamUser)) > 0) {
            return getTeamResponse(teamUser.getTeamId());
        }

        try {
            jdbcTemplate.update(INSERT_TEAM_USER, teamUserToSql(teamUser));

            return getTeamResponse(teamUser.getTeamId());
        } catch (DuplicateKeyException e) {
            throw new BadRequestException(String.format("Пользователь с id '%s' уже приписан к команде с id '%s'", teamUser.getUserId(), teamUser.getTeamId()));
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException(String.format("Команда с id '%s' не найдена", teamUser.getTeamId()));
        }
    }

    public TeamResponse getTeamResponse(final Long teamId) {
        TeamResponse teamResponse = jdbcTemplate.queryForObject(SELECT, new MapSqlParameterSource("id", teamId), teamResponseMapper);

        if (teamResponse != null) {
            teamResponse.setUsers(jdbcTemplate.query(SELECT_TEAM_USERS, new MapSqlParameterSource("team_id", teamResponse.getId()), (rs, rowNum) -> rs.getLong("user_id")));
        }

        return teamResponse;
    }

    public List<Long> getTeamUsers(final Long teamId) {
        return jdbcTemplate.query(SELECT_TEAM_USERS, new MapSqlParameterSource("team_id", teamId), (rs, rowNum) -> rs.getLong("user_id"));
    }

    public void deleteTeamUser(final TeamUser teamUser) {
        if (jdbcTemplate.update(DELETE_TEAM_USER, teamUserToSql(teamUser)) == 0) {
            throw new BadRequestException(String.format("Пользователь с id '%s' не приписан к команде '%s'", teamUser.getUserId(), teamUser.getTeamId()));
        }
    }

    public MapSqlParameterSource teamToSql(final Team team) {
        final MapSqlParameterSource params = new MapSqlParameterSource();

        params.addValue("title", team.getTitle());
        params.addValue("description", team.getDescription());
        params.addValue("owner_id", team.getOwnerId());

        return params;
    }

    public MapSqlParameterSource teamUserToSql(final TeamUser teamUser) {
        final MapSqlParameterSource params = new MapSqlParameterSource();

        params.addValue("team_id", teamUser.getTeamId());
        params.addValue("user_id", teamUser.getUserId());

        return params;
    }
}
