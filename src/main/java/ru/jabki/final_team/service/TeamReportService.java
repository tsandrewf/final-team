package ru.jabki.final_team.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import ru.jabki.final_team.exception.TeamByIdNotFoundException;
import ru.jabki.final_team.model.Status;
import ru.jabki.final_team.model.TeamPerformanceReportRequest;
import ru.jabki.final_team.model.TeamPerformanceReportResponse;
import ru.jabki.final_team.model.TodoResponse;
import ru.jabki.final_team.exception.BadRequestException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class TeamReportService {

    private final RestClient restClient;
    private final TeamService teamService;

    public TeamReportService(@Value("${external.todo.service.baseurl:http://localhost:8080}") String baseUrl, TeamService teamService) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.teamService = teamService;
    }

    @Transactional(readOnly = true)
    public TeamPerformanceReportResponse getTeamPerformanceReportResponse(final TeamPerformanceReportRequest teamPerformanceReport) {
        validate(teamPerformanceReport);

        Long teamId = teamPerformanceReport.getTeamId();

        List<TodoResponse> todos = getTodos(getTeamUserIds(teamId));

        long todoCount = 0L;
        Map<Status, Long> statusTodoCount = new HashMap<>();
        Map<Long, Long> userTodoCount = new HashMap<>();
        long todoCompletionTime = 0L;
        if (todos != null) {
            for (TodoResponse todo: todos) {
                if (todo.getCreatedAt().isBefore(teamPerformanceReport.getPeriodEnd().atStartOfDay())
                        && (
                        (todo.getStatus() == Status.TO_DO) || (todo.getStatus() == Status.IN_PROGRESS) ||
                                (todo.getStatus() == Status.DONE && todo.getUpdatedAt().isAfter(teamPerformanceReport.getPeriodBeg().atStartOfDay()))
                )) {
                    todoCount++;

                    if (statusTodoCount.containsKey(todo.getStatus())) {
                        statusTodoCount.put(todo.getStatus(), statusTodoCount.get(todo.getStatus()) + 1);
                    } else {
                        statusTodoCount.put(todo.getStatus(), 1L);
                    }

                    if (userTodoCount.containsKey(todo.getAssigneeId())) {
                        userTodoCount.put(todo.getAssigneeId(), userTodoCount.get(todo.getAssigneeId()) + 1);
                    } else {
                        userTodoCount.put(todo.getAssigneeId(), 1L);
                    }

                    todoCompletionTime += todo.getCreatedAt().until(todo.getStatus() == Status.DONE ? todo.getUpdatedAt() : LocalDateTime.now(), ChronoUnit.SECONDS);
                }
            }
        }

        return new TeamPerformanceReportResponse(teamId
                , teamPerformanceReport.getPeriodBeg()
                , teamPerformanceReport.getPeriodEnd()
                , todoCount
                , statusTodoCount
                , userTodoCount
                , todoCount > 0 ? todoCompletionTime / todoCount : null
        );
    }

    private void validate(final TeamPerformanceReportRequest teamPerformanceReport) {
        Long teamId = teamPerformanceReport.getTeamId();

        if (teamId == null) {
            throw new BadRequestException("Не задан id команды");
        }

        if (teamPerformanceReport.getPeriodBeg().isAfter(teamPerformanceReport.getPeriodEnd())) {
            throw new BadRequestException(String.format("Дата начала периода '%s' превышает дату окончания периода '%s'",
                    teamPerformanceReport.getPeriodBeg(),
                    teamPerformanceReport.getPeriodEnd()));
        }

        List<Long> teamUsers = teamService.getTeamUsers(teamId);

        if (teamUsers == null || teamUsers.isEmpty()) {
            throw new TeamByIdNotFoundException(teamId);
        }
    }

    private String getTeamUserIds(final long teamId) {
        StringBuilder params = new StringBuilder();
        for (Long userId: teamService.getTeamUsers(teamId)) {
            params.append(params.toString().isBlank() ? "?" : "&").append("userId=").append(userId.toString());
        }

        return params.toString();
    }

    private List<TodoResponse> getTodos(String teamUserIds) {
        List<TodoResponse> todos;
        if (teamUserIds.isBlank()) {
            todos = new ArrayList<>();
        } else {
            todos = restClient
                    .get()
                    .uri("/api/v1/todo/listByUserIds/" + teamUserIds)
                    .header("Authorization", "Basic " + new String(Base64.getEncoder().encode((SecurityContextHolder.getContext().getAuthentication().getName() + ":").getBytes(StandardCharsets.US_ASCII))))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        }

        return todos;
    }
}
