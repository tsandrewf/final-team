package ru.jabki.final_team.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class Team {

    private String title;
    private String description;
    private Long ownerId;
}
