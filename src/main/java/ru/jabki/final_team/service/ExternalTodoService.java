package ru.jabki.final_team.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.jabki.final_team.exception.TeamByIdNotFoundException;
import ru.jabki.final_team.model.TodoResponse;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Base64;

@Service
public class ExternalTodoService {

    private final RestClient restClient;
    private final TeamService teamService;

    public ExternalTodoService(@Value("${external.todo.service.baseurl:http://localhost:8080}") String baseUrl, TeamService teamService) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.teamService = teamService;
    }

    public List<TodoResponse> getTodosByTeamId(Long teamId) {

        StringBuilder params = new StringBuilder();
        List<Long> teamUsers = teamService.getTeamUsers(teamId);

        if (teamUsers == null || teamUsers.isEmpty()) {
            throw new TeamByIdNotFoundException(teamId);
        }

        for (Long userId: teamUsers) {
            params.append(params.toString().isBlank() ? "?" : "&").append("userId=").append(userId.toString());
        }

        if (params.toString().isBlank()) {
            return new ArrayList<>();
        }

        return restClient
                .get()
                .uri("/api/v1/todo/listByUserIds/" + params)
                .header("Authorization", "Basic " + new String(Base64.getEncoder().encode((SecurityContextHolder.getContext().getAuthentication().getName() + ":").getBytes(StandardCharsets.US_ASCII))))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }
}
