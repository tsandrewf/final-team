package ru.jabki.final_team.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.jabki.final_team.model.TeamPerformanceReport;
import ru.jabki.final_team.model.TeamPerformanceReportResponse;
import ru.jabki.final_team.service.TeamReportService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/team_report")
@Tag(name = "Отчеты по командам")
public class TeamReportController {

    private final TeamReportService teamReportService;

    @GetMapping("/performance_report")
    @Operation(summary = "Получить задачи команды")
    public TeamPerformanceReportResponse getTeamPerformanceReportResponse(TeamPerformanceReport teamPerformanceReport) {
        return teamReportService.getTeamPerformanceReportResponse(teamPerformanceReport);
    }
}
