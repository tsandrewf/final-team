package ru.jabki.final_team.model;


import lombok.Data;

@Data
public class ApiError {

    final boolean success;
    final String message;
}
