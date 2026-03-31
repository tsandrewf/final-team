package ru.jabki.final_team.repository;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.jabki.final_team.model.TeamResponse;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class TeamResponseMapper implements RowMapper<TeamResponse> {

    @Override
    public TeamResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        return TeamResponse.builder()
                .id(rs.getLong("id"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .ownerId(rs.getLong("owner_id"))
                .build();
    }
}
