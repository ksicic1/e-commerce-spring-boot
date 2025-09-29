CREATE TABLE IF NOT EXISTS INVENTORY(
                                        PRODUCT_ID SERIAL not null,
                                        STOCK INTEGER not null,
                                        PRIMARY KEY ( PRODUCT_ID )
    );