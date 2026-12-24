-- Creates the 50 deterministic test products used by performance-testing/script.js
-- if they do not exist, or replenishes their stock if they already exist.
INSERT INTO product (id, name, description, amount, price, version, created_at, updated_at)
SELECT
    ('00000000-0000-4000-8000-' || LPAD(i::text, 12, '0'))::uuid AS id,
    'Perf Test Product ' || LPAD(i::text, 2, '0') AS name,
    'Seeded product #' || i || ' for performance testing' AS description,
    100000 AS amount,
    ROUND((10.00 + (i * 5.25))::numeric, 2) AS price,
    0 AS version,
    CURRENT_TIMESTAMP AS created_at,
    CURRENT_TIMESTAMP AS updated_at
FROM generate_series(1, 50) AS i
ON CONFLICT (id) DO UPDATE
SET
    amount = EXCLUDED.amount,
    version = COALESCE(product.version, 0) + 1,
    updated_at = CURRENT_TIMESTAMP;
