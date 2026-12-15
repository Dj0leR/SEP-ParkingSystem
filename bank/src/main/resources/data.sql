-- Registered merchants (PSP's identity at the bank)
INSERT INTO registered_merchants (id, merchant_id, name, active, created_at) VALUES
    (1, 'PSP_MERCHANT_001', 'SEP Payment Service Provider', true, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Test accounts with balance
INSERT INTO accounts (id, account_number, balance, reserved_amount, currency, created_at) VALUES
    (1, 'RS35260005601001611379', 100000.00, 0.00, 'RSD', CURRENT_TIMESTAMP),
    (2, 'RS35160005400000123456', 50000.00, 0.00, 'RSD', CURRENT_TIMESTAMP),
    (3, 'RS35170003001234567890', 500.00, 0.00, 'RSD', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Test cards (PANs pass Luhn validation)
-- Card 1: Visa, plenty of funds
INSERT INTO cards (id, pan, security_code, card_holder_name, expiry_date, account_id, active, created_at) VALUES
    (1, '4539578763621486', '123', 'PETAR PETROVIC', '12/28', 1, true, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Card 2: MasterCard, plenty of funds
INSERT INTO cards (id, pan, security_code, card_holder_name, expiry_date, account_id, active, created_at) VALUES
    (2, '5425233430109903', '456', 'JANA JOVANOVIC', '06/29', 2, true, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Card 3: Visa, low balance (500 RSD - for testing insufficient funds)
INSERT INTO cards (id, pan, security_code, card_holder_name, expiry_date, account_id, active, created_at) VALUES
    (3, '4916338506082832', '789', 'MARKO MARKOVIC', '03/27', 3, true, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('registered_merchants', 'id'), (SELECT COALESCE(MAX(id),0) FROM registered_merchants));
SELECT setval(pg_get_serial_sequence('accounts', 'id'), (SELECT COALESCE(MAX(id),0) FROM accounts));
SELECT setval(pg_get_serial_sequence('cards', 'id'), (SELECT COALESCE(MAX(id),0) FROM cards));
