-- Parking system merchant registration
INSERT INTO merchants (id, merchant_id, merchant_password, name, bank_merchant_id,
                       success_url, failed_url, error_url, callback_url, active, created_at) VALUES
    (1, 'PARKING_SYSTEM', 'parking123', 'Online Parking System', 'PSP_MERCHANT_001',
     'https://localhost:8090/payment/success', 'https://localhost:8090/payment/failed',
     'https://localhost:8090/payment/error', 'https://parking:8080/api/payment-callback',
     true, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('merchants', 'id'), (SELECT COALESCE(MAX(id),0) FROM merchants));
