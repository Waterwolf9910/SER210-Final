process.env.LOG_LEVEL = "silent";

import { describe, test, expect, beforeEach, afterEach } from "bun:test";
import { Database } from "bun:sqlite";
import type { Server } from "http";
import { createApp } from "../app";

let server: Server;
let baseUrl: string;

beforeEach(async () => {
  const db = new Database(":memory:");
  db.exec("PRAGMA foreign_keys = ON");
  const { app } = createApp({ db: db as any });
  await new Promise<void>((resolve) => {
    server = app.listen(0, "127.0.0.1", () => resolve());
  });
  const addr = server.address();
  if (addr === null || typeof addr === "string") throw new Error("no address");
  baseUrl = `http://127.0.0.1:${addr.port}`;
});

afterEach(async () => {
  await new Promise<void>((resolve, reject) =>
    server.close((err) => (err ? reject(err) : resolve())),
  );
});

describe("API endpoints", () => {
  test("POST /api/login authenticates the seeded user", async () => {
    const res = await fetch(`${baseUrl}/api/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email: "demo@example.com", password: "user" }),
    });
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body.email).toBe("demo@example.com");
    expect(body.username).toBe("user");
  });

  test("POST /api/signup creates a new user", async () => {
    const res = await fetch(`${baseUrl}/api/signup`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        username: "alice",
        password: "pw",
        name: "Alice",
        email: "alice@example.com",
      }),
    });
    expect(res.status).toBe(201);
    const body = await res.json();
    expect(body.username).toBe("alice");
    expect(body.id).toBeGreaterThan(0);
  });

  test("GET /api/users/:userId/accounts returns the seeded accounts", async () => {
    const res = await fetch(`${baseUrl}/api/users/1/accounts`);
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body).toHaveLength(2);
    expect(body[0].user_id).toBe(1);
  });

  test("POST /api/users/:userId/accounts creates an account", async () => {
    const res = await fetch(`${baseUrl}/api/users/1/accounts`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ name: "Vacation", initial_balance: 250 }),
    });
    expect(res.status).toBe(201);
    const body = await res.json();
    expect(body.name).toBe("Vacation");
    expect(body.balance).toBe(250);
    expect(body.acc_num).toMatch(/^\d{10}$/);
  });

  test("GET /api/accounts/:id returns a single account", async () => {
    const res = await fetch(`${baseUrl}/api/accounts/1`);
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body.id).toBe(1);
    expect(body.name).toBe("Checking");
    expect(body.balance).toBe(1000);
  });

  test("GET /api/accounts/by-num/:accNum looks up by account number", async () => {
    const seeded = await (await fetch(`${baseUrl}/api/accounts/1`)).json();
    const res = await fetch(`${baseUrl}/api/accounts/by-num/${seeded.acc_num}`);
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body.id).toBe(1);
  });

  test("GET /api/accounts/:accountId/transactions returns transactions", async () => {
    await fetch(`${baseUrl}/api/transfer`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ from_account_id: 1, to_account_id: 2, amount: 50 }),
    });
    const res = await fetch(`${baseUrl}/api/accounts/1/transactions`);
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body).toHaveLength(1);
    expect(body[0].amount).toBe(-50);
  });

  test("POST /api/transfer moves money between accounts", async () => {
    const res = await fetch(`${baseUrl}/api/transfer`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        from_account_id: 1,
        to_account_id: 2,
        amount: 100,
        category: "test",
      }),
    });
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body.success).toBe(true);
    const checking = await (await fetch(`${baseUrl}/api/accounts/1`)).json();
    expect(checking.balance).toBe(900);
  });

  test("GET /api/users/:userId/budgets returns an empty list initially", async () => {
    const res = await fetch(`${baseUrl}/api/users/1/budgets`);
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body).toEqual([]);
  });

  test("POST /api/users/:userId/budgets creates a budget", async () => {
    const res = await fetch(`${baseUrl}/api/users/1/budgets`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ category: "food", monthly_limit: 200 }),
    });
    expect(res.status).toBe(201);
    const body = await res.json();
    expect(body.category).toBe("food");
    expect(body.monthly_limit).toBe(200);
  });

  test("PUT /api/budgets/:id updates a budget", async () => {
    const created = await (
      await fetch(`${baseUrl}/api/users/1/budgets`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ category: "food", monthly_limit: 200 }),
      })
    ).json();
    const res = await fetch(`${baseUrl}/api/budgets/${created.id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ monthly_limit: 500 }),
    });
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body.monthly_limit).toBe(500);
    expect(body.category).toBe("food");
  });

  test("DELETE /api/budgets/:id deletes a budget", async () => {
    const created = await (
      await fetch(`${baseUrl}/api/users/1/budgets`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ category: "rent", monthly_limit: 1000 }),
      })
    ).json();
    const res = await fetch(`${baseUrl}/api/budgets/${created.id}`, { method: "DELETE" });
    expect(res.status).toBe(200);
    const body = await res.json();
    expect(body.success).toBe(true);
  });
});
