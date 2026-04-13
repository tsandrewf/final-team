package ru.jabki.final_team.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.jabki.final_team.model.TeamPerformanceReportRequest;
import ru.jabki.final_team.model.TeamPerformanceReportResponse;
import ru.jabki.final_team.service.TeamReportService;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/team_report")
@Tag(name = "Отчеты по командам")
public class TeamReportController {

    private final TeamReportService teamReportService;

    @GetMapping("/{id}/performance_report")
    @Operation(summary = "Получить отчет о работе команды за указанный промежуток")
    public TeamPerformanceReportResponse getTeamPerformanceReportResponseNew(@PathVariable("id") Long id, LocalDate periodBeg, LocalDate periodEnd) {
        return teamReportService.getTeamPerformanceReportResponse(new TeamPerformanceReportRequest(id, periodBeg, periodEnd));
    }
}
