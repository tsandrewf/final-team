package ru.jabki.final_team.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class TeamPerformanceReportResponse {
    private Long teamId;
    private LocalDate periodBeg;
    private LocalDate periodEnd;
    private Long todoCount;
    private Map<Status, Long> statusTodoCount;
    private Map<Long, Long> userTodoCount;
    private Long averageTodoCompletionTime;
}
