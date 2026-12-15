INSERT INTO parking_zones (id, name, code, price_per_hour, currency, min_duration_minutes, max_duration_minutes, max_extensions, extension_allowed, active) VALUES
    (1, 'Zona A - Centar', 'A', 120.00, 'RSD', 30, 180, 2, true, true),
    (2, 'Zona B - Siri centar', 'B', 80.00, 'RSD', 30, 300, 3, true, true),
    (3, 'Zona C - Periferija', 'C', 40.00, 'RSD', 60, 1440, 5, true, true)
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('parking_zones', 'id'), (SELECT COALESCE(MAX(id),0) FROM parking_zones));
