CREATE TABLE IF NOT EXISTS wallets
(
    id      UUID           NOT NULL DEFAULT gen_random_uuid(),
    balance NUMERIC(19, 2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_wallets PRIMARY KEY (id)
);

INSERT INTO wallets (id, balance)
VALUES ('642ad75f-3911-43f9-8193-209297783535', 1000.00),
       ('2660e6a2-17bf-42b7-94a4-fcfa7c237ff9', 500.00)
ON CONFLICT (id) DO NOTHING;