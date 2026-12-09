-- Local database of the app (subman_local), run by Database.createTables() on every start.
-- Columns and checks are the same as in the API tables, so sync can copy rows 1:1.
-- No user_id: everything here belongs to whoever uses this computer.

CREATE TABLE IF NOT EXISTS payment_methods (
    id               UUID PRIMARY KEY,
    -- unique like in the API (existsByLabel)
    label            VARCHAR(255) NOT NULL UNIQUE,
    type             VARCHAR(255) NOT NULL
        CHECK (type IN ('CREDIT_CARD', 'DEBIT_CARD', 'PAYPAL', 'BANK_TRANSFER', 'CASH_ON_DELIVERY')),
    last_four_digits VARCHAR(4)
);

CREATE TABLE IF NOT EXISTS subscriptions (
    id                UUID PRIMARY KEY,
    title             VARCHAR(100)  NOT NULL,
    plan              VARCHAR(50),
    price             NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    billing_cycle     VARCHAR(255)  NOT NULL CHECK (billing_cycle IN ('MONTHLY', 'YEARLY')),
    next_billing_date DATE          NOT NULL,
    -- no ON DELETE: a method used by a subscription can't be removed, same as in the API
    payment_method_id UUID          NOT NULL REFERENCES payment_methods (id),

    -- only in the app, not in the API
    color             VARCHAR(7)    NOT NULL DEFAULT '#abd1c6',
    pinned            BOOLEAN       NOT NULL DEFAULT FALSE
);

-- settings of the app on this computer (only in the app, not in the API):
-- signed in account, sync switch, app PIN (hashed). One row per setting, missing row = not set
CREATE TABLE IF NOT EXISTS app_settings (
    key   VARCHAR(50) PRIMARY KEY,
    value VARCHAR(255) NOT NULL
);
