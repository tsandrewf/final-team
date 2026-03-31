package ru.jabki.final_team.exception;

public class TeamByIdNotFoundException extends RuntimeException {

    public TeamByIdNotFoundException(final long id) {
        super(String.format("Команда с id %s не найдена", id));
    }
}
