package ru.jabki.final_team.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class TeamResponse {

    private Long id;
    private String title;
    private String description;
    private Long ownerId;
    private List<Long> users;
}
