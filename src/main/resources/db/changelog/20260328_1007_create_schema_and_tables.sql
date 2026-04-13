CREATE SCHEMA final_team;

CREATE TABLE final_team.team (
    id SERIAL PRIMARY KEY,
    title VARCHAR NOT NULL,
    description VARCHAR NOT NULL,
    owner_id INTEGER NOT NULL
);

CREATE TABLE final_team.team_user (
    team_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    PRIMARY KEY (team_id, user_id)
);