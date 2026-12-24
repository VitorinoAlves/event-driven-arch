SELECT
    COUNT(*) AS total_orders,
    COUNT(*) FILTER (WHERE order_status = 'PAID') AS paid_orders,
    COUNT(*) FILTER (WHERE order_status = 'CANCELLED') AS cancelled_orders,
    COUNT(*) FILTER (WHERE order_status NOT IN ('PAID', 'CANCELLED')) AS still_pending,
    ROUND(PERCENTILE_CONT(0.50) WITHIN GROUP (
        ORDER BY EXTRACT(EPOCH FROM (updated_at - created_at)) * 1000
    )::numeric, 2) AS p50_ms,
    ROUND(PERCENTILE_CONT(0.95) WITHIN GROUP (
        ORDER BY EXTRACT(EPOCH FROM (updated_at - created_at)) * 1000
    )::numeric, 2) AS p95_ms,
    ROUND(PERCENTILE_CONT(0.99) WITHIN GROUP (
        ORDER BY EXTRACT(EPOCH FROM (updated_at - created_at)) * 1000
    )::numeric, 2) AS p99_ms,
    ROUND(MAX(
        EXTRACT(EPOCH FROM (updated_at - created_at)) * 1000
    )::numeric, 2) AS max_ms
FROM orders
WHERE client LIKE 'smoke-20261223-210305%';