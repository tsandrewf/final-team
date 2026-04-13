package ru.jabki.final_team.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.jabki.final_team.model.Team;
import ru.jabki.final_team.model.TeamResponse;
import ru.jabki.final_team.model.TeamUser;
import ru.jabki.final_team.model.TodoResponse;
import ru.jabki.final_team.service.ExternalTodoService;
import ru.jabki.final_team.service.TeamService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/team")
@Tag(name = "Команды")
public class TeamController {

    private final TeamService teamService;
    private final ExternalTodoService externalTodoService;

    @PostMapping
    @Operation(summary = "Создать команду")
    public TeamResponse create(@RequestBody final Team team) {
        return teamService.create(team);
    }

    @PostMapping("/user/add/")
    @Operation(summary = "Добавить пользователя в команду")
    public TeamResponse addUser(@RequestBody final TeamUser teamUser) {
        return teamService.addUser(teamUser);
    }

    @DeleteMapping("/user/delete/")
    @Operation(summary = "Удаление пользователя из команды")
    @ResponseBody
    public Map<String, Boolean> delete(TeamUser teamUser) {
        teamService.delete(teamUser);
        return Collections.singletonMap("success", true);
    }

    @GetMapping("/{id}/todos")
    @Operation(summary = "Получить задачи команды")
    public List<TodoResponse> getTodosByTeamId(@PathVariable("id") Long id) {
        return externalTodoService.getTodosByTeamId(id);
    }
}
