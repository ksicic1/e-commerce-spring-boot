CREATE TABLE IF NOT EXISTS PRODUCT(
                                      ID SERIAL not null,
                                      NAME VARCHAR(100) unique not null,
    PRICE NUMERIC(10,2) not null,
    PRIMARY KEY ( ID )
    );