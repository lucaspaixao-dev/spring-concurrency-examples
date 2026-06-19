CREATE TABLE IF NOT EXISTS payments
(
    id              VARCHAR(255)   NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL,
    idempotency_key VARCHAR(255)   NOT NULL,
    status          VARCHAR(20)    NOT NULL,
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uq_payments_idempotency_key UNIQUE (idempotency_key)
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_payments_completed_by_id ON payments (id) WHERE status = 'COMPLETED';
