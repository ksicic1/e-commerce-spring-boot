CREATE TABLE IF NOT EXISTS USERS(
                                    ID SERIAL not null,
                                    EMAIL VARCHAR(100) not null,
    PASSWORD VARCHAR(255) not null,
    ROLE VARCHAR(50) NOT NULL,
    PRIMARY KEY ( ID )
);