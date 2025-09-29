INSERT INTO "users" (email, password, role)
SELECT 'email@test.com',
       '$2a$10$kUUP5M1bSWDmFxyICOYm1OIw444lNS5BP/syNDwABtPZJtQ8Azale', 'ADMIN'
    WHERE NOT EXISTS (
    SELECT 1
    FROM "users"
    WHERE email = 'email@test.com'
);