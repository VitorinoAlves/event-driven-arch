import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8081';
const PRODUCT_COUNT = 50;
const MIN_ITEMS_PER_ORDER = 1;
const MAX_ITEMS_PER_ORDER = 3;
const MIN_QUANTITY_PER_ITEM = 1;
const MAX_QUANTITY_PER_ITEM = 3;

// Deterministic IDs matching performance-testing/seed-products.sql
const PRODUCT_IDS = Array.from({ length: PRODUCT_COUNT }, (_, index) => {
  const suffix = String(index + 1).padStart(12, '0');
  return `00000000-0000-4000-8000-${suffix}`;
});

export const options = {
  vus: 2,
  iterations: 10,
  thresholds: {
    http_req_failed: ['rate==0'],
    http_req_duration: ['p(95)<1000'],
  },
};

function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function buildOrderItems() {
  const itemCount = randomInt(MIN_ITEMS_PER_ORDER, MAX_ITEMS_PER_ORDER);
  const selectedIndices = new Set();

  while (selectedIndices.size < itemCount) {
    selectedIndices.add(randomInt(0, PRODUCT_IDS.length - 1));
  }

  return Array.from(selectedIndices, (index) => ({
    productId: PRODUCT_IDS[index],
    quantity: randomInt(MIN_QUANTITY_PER_ITEM, MAX_QUANTITY_PER_ITEM),
  }));
}

function parseJsonSafely(res) {
  try {
    return res.json();
  } catch {
    return null;
  }
}

export function setup() {
  const defaultPrefix = `smoke-${new Date().toISOString().replace(/[-:.]/g, '')}`;
  const runPrefix = __ENV.RUN_PREFIX || defaultPrefix;
  console.log(`Starting POST /orders smoke test with client prefix: ${runPrefix}`);
  return { runPrefix };
}

export default function (data) {
  const client = `${data.runPrefix}-vu${__VU}-iter${__ITER}`;
  const payload = JSON.stringify({
    client,
    items: buildOrderItems(),
  });

  const res = http.post(`${BASE_URL}/orders`, payload, {
    headers: { 'Content-Type': 'application/json' },
  });

  const body = parseJsonSafely(res);

  const ok = check(res, {
    'status is 201': (r) => r.status === 201,
    'has Location header': (r) => Boolean(r.headers.Location || r.headers.location),
    'response has order id': () => Boolean(body && body.id),
    'response client matches request': () => Boolean(body && body.client === client),
  });

  if (!ok) {
    console.error(`Order creation failed for client=${client}: status=${res.status} body=${res.body}`);
  }

  sleep(0.5);
}
