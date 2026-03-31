package ru.jabki.final_team.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
public class TeamPerformanceReport {
    private Long teamId;
    private LocalDate periodBeg;
    private LocalDate periodEnd;
}
