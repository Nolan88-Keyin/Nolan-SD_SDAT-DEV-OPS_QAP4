CREATE TABLE members (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_name VARCHAR(255),
    member_address TEXT,
    member_email_address VARCHAR(255),
    member_phone_number VARCHAR(50),
    membership_start_date DATE,
    membership_type VARCHAR(20)
);

CREATE TABLE tournaments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    start_date DATE,
    end_date DATE,
    location VARCHAR(255),
    entry_fee NUMERIC(12, 2),
    cash_prize_amount NUMERIC(12, 2)
);

CREATE TABLE tournament_members (
    tournament_id BIGINT NOT NULL REFERENCES tournaments(id),
    member_id BIGINT NOT NULL REFERENCES members(id),
    PRIMARY KEY (tournament_id, member_id)
);
