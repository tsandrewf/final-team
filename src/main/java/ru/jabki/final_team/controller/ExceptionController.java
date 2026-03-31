package ru.jabki.final_team.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.jabki.final_team.exception.TeamByIdNotFoundException;
import ru.jabki.final_team.model.ApiError;

@RestControllerAdvice
public class ExceptionController {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUserError(final Exception exception) {
        return ResponseEntity.badRequest()
                .body(
                        new ApiError(
                                false,
                                exception.getMessage()
                        )
                );
    }

    @ExceptionHandler(TeamByIdNotFoundException.class)
    public ResponseEntity<ApiError> handleUserByIdNotFoundError(final TeamByIdNotFoundException exception) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        new ApiError(
                                false,
                                exception.getMessage()
                        )
                );
    }
}
