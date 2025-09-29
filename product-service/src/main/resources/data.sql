INSERT INTO product (name, price) VALUES
                                      ('Laptop', 1200.00),
                                      ('Smartphone', 800.00),
                                      ('Headphones', 200.00)
    ON CONFLICT DO NOTHING;