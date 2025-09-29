INSERT INTO INVENTORY (PRODUCT_ID, STOCK) VALUES
                                              (1, 10),
                                              (2, 4),
                                              (3, 20)
    ON CONFLICT DO NOTHING;