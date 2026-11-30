2

CREATE TABLE GitRepository(
	id INTEGER AUTO_INCREMENT PRIMARY KEY,
	repo_url VARCHAR(255) NOT NULL,
	repo_token VARCHAR(255) NOT NULL
); s

CREATE TABLE GitProject(
	projectId INTEGER,
    gitId    INTEGER,
    PRIMARY KEY (projectId, gitId),
    CONSTRAINT fk_gitproject_project FOREIGN KEY (projectId) REFERENCES projects (id),
    CONSTRAINT fk_gitproject_git FOREIGN KEY (gitId) REFERENCES GitRepository (id)
);

CREATE TABLE PlayerGitName(
	playerId INTEGER,
    gitId    INTEGER,
    gitName  VARCHAR(50),
    PRIMARY KEY (playerId, gitId),
    CONSTRAINT fk_playergitname_player FOREIGN KEY (playerId) REFERENCES players (id),
    CONSTRAINT fk_playergitname_git FOREIGN KEY (gitId) REFERENCES GitRepository (id)
);

CREATE TABLE PlayerCurrentlyDev(
	playerId INTEGER,
	stateId INTEGER,
	PRIMARY KEY (playerId, stateId),
    CONSTRAINT fk_playerstate_player FOREIGN KEY (playerId) REFERENCES players (id),
    CONSTRAINT fk_playerstate_state FOREIGN KEY (stateId) REFERENCES states (id)
);

CREATE TABLE PlayerCommit(
	playerId INTEGER NOT NULL,
	taskId INTEGER NOT NULL,
	commitId VARCHAR(255) NOT NULL,
	gitId INTEGER NOT NULL,
	PRIMARY KEY (gitId, commitId),
	CONSTRAINT fk_playercommit_player FOREIGN KEY (playerId) REFERENCES players (id),
	CONSTRAINT fk_playercommit_git FOREIGN KEY (gitId) REFERENCES GitRepository (id),
	CONSTRAINT fk_playercommit_task FOREIGN KEY (taskId) REFERENCES tasks (id)
	
);