-- Users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Groups (avoid reserved word "group")
CREATE TABLE expense_groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    base_currency CHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_base_currency CHECK (base_currency ~ '^[A-Z]{3}$')
);

-- Group members (many-to-many)
CREATE TABLE group_members (
    group_id BIGINT NOT NULL REFERENCES expense_groups(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(30) NOT NULL DEFAULT 'MEMBER',
    joined_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (group_id, user_id)
);

-- Expenses
CREATE TABLE expenses (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES expense_groups(id) ON DELETE CASCADE,
    payer_id BIGINT NOT NULL REFERENCES users(id),
    amount NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL,
    split_type VARCHAR(20) NOT NULL, -- EQUAL | EXACT | PERCENTAGE
    description TEXT,
    expense_date DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_expense_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX idx_expenses_group ON expenses(group_id);
CREATE INDEX idx_expenses_payer ON expenses(payer_id);

-- Expense shares (one per participant)
CREATE TABLE expense_shares (
    id BIGSERIAL PRIMARY KEY,
    expense_id BIGINT NOT NULL REFERENCES expenses(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    share_amount NUMERIC(12,2) NOT NULL CHECK (share_amount >= 0),
    share_percent NUMERIC(5,2), -- nullable; used for percentage splits
    UNIQUE (expense_id, user_id)
);

CREATE INDEX idx_expense_shares_user ON expense_shares(user_id);

-- Settlements (A pays B)
CREATE TABLE settlements (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES expense_groups(id) ON DELETE CASCADE,
    from_user_id BIGINT NOT NULL REFERENCES users(id),
    to_user_id BIGINT NOT NULL REFERENCES users(id),
    amount NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_settle_users CHECK (from_user_id <> to_user_id),
    CONSTRAINT chk_settle_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX idx_settlements_group ON settlements(group_id);
CREATE INDEX idx_settlements_from ON settlements(from_user_id);
CREATE INDEX idx_settlements_to ON settlements(to_user_id);

-- (Optional) Audit events to support "history" filters later
CREATE TABLE audit_events (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT REFERENCES expense_groups(id) ON DELETE CASCADE,
    event_type VARCHAR(20) NOT NULL, -- EXPENSE | SETTLEMENT
    payload JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Helpful comments
COMMENT ON TABLE expense_groups IS 'Group-level base currency enforced at service layer for expenses/settlements';
COMMENT ON COLUMN expenses.split_type IS 'EQUAL | EXACT | PERCENTAGE';
