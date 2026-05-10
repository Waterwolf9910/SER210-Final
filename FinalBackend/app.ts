import express, { type NextFunction, type Request, type Response } from "express";
import { randomInt, randomUUID } from "crypto";
import { createLogger, type Logger } from "./logger.js";
import type {
  Account,
  Budget,
  CreateAccountRequest,
  CreateBudgetRequest,
  LoginRequest,
  SignupRequest,
  Transaction,
  TransferRequest,
  UpdateBudgetRequest,
  User,
} from "./types.js";

declare global {
  namespace Express {
    interface Request {
      reqId: string;
      log: Logger;
    }
  }
}

// Minimal duck-typed shape that both better-sqlite3 and bun:sqlite satisfy.
// Using `any` here keeps the file driver-agnostic so tests can swap in bun:sqlite.
export interface SqliteDb {
  exec(sql: string): unknown;
  prepare(sql: string): {
    run(...params: any[]): { lastInsertRowid: number | bigint; changes: number };
    get(...params: any[]): any;
    all(...params: any[]): any[];
  };
  transaction<T extends (...args: any[]) => any>(fn: T): T;
}

export interface CreateAppOptions {
  db: SqliteDb;
}

export function createApp({ db }: CreateAppOptions) {
  const log = createLogger("app");
  const dbLog = log.child("db");
  const httpLog = log.child("http");

  db.exec(`
    CREATE TABLE IF NOT EXISTS users (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      username TEXT UNIQUE NOT NULL,
      password TEXT NOT NULL,
      name TEXT NOT NULL DEFAULT '',
      email TEXT NOT NULL DEFAULT '',
      number TEXT NOT NULL DEFAULT '',
      dob INTEGER NOT NULL DEFAULT 0,
      friend_numbers TEXT NOT NULL DEFAULT '[]'
    );
    CREATE TABLE IF NOT EXISTS accounts (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      user_id INTEGER NOT NULL REFERENCES users(id),
      name TEXT NOT NULL,
      balance REAL NOT NULL DEFAULT 0,
      acc_num TEXT UNIQUE,
      route_num TEXT,
      card_num TEXT
    );
    CREATE TABLE IF NOT EXISTS transactions (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      account_id INTEGER NOT NULL REFERENCES accounts(id),
      amount REAL NOT NULL,
      vendor_name TEXT,
      category TEXT,
      date INTEGER NOT NULL DEFAULT (unixepoch())
    );
    CREATE TABLE IF NOT EXISTS budgets (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      user_id INTEGER NOT NULL REFERENCES users(id),
      category TEXT NOT NULL,
      monthly_limit REAL NOT NULL DEFAULT 0,
      UNIQUE(user_id, category)
    );
  `);

  function columnExists(table: string, column: string): boolean {
    const rows = db.prepare(`PRAGMA table_info(${table})`).all() as { name: string }[];
    return rows.some((r) => r.name === column);
  }

  function addColumnIfMissing(table: string, column: string, ddl: string) {
    if (!columnExists(table, column)) {
      dbLog.info("Adding missing column", { table, column });
      db.exec(`ALTER TABLE ${table} ADD COLUMN ${ddl}`);
    }
  }

  addColumnIfMissing("users", "name", "name TEXT NOT NULL DEFAULT ''");
  addColumnIfMissing("users", "email", "email TEXT NOT NULL DEFAULT ''");
  addColumnIfMissing("users", "number", "number TEXT NOT NULL DEFAULT ''");
  addColumnIfMissing("users", "dob", "dob INTEGER NOT NULL DEFAULT 0");
  addColumnIfMissing("users", "friend_numbers", "friend_numbers TEXT NOT NULL DEFAULT '[]'");
  addColumnIfMissing("accounts", "acc_num", "acc_num TEXT");
  addColumnIfMissing("accounts", "route_num", "route_num TEXT");
  addColumnIfMissing("accounts", "card_num", "card_num TEXT");
  addColumnIfMissing("transactions", "category", "category TEXT");

  if (!columnExists("transactions", "vendor_name") && columnExists("transactions", "description")) {
    db.exec(`ALTER TABLE transactions RENAME COLUMN description TO vendor_name`);
  } else if (!columnExists("transactions", "vendor_name")) {
    db.exec(`ALTER TABLE transactions ADD COLUMN vendor_name TEXT`);
  }

  function hydrateUser<T extends { friend_numbers?: unknown } | undefined>(row: T): T {
    if (!row) return row;
    const raw = (row as any).friend_numbers;
    let parsed: string[] = [];
    if (typeof raw === "string" && raw.length) {
      try {
        const v = JSON.parse(raw);
        if (Array.isArray(v)) parsed = v.map(String);
      } catch {}
    } else if (Array.isArray(raw)) {
      parsed = raw.map(String);
    }
    (row as any).friend_numbers = parsed;
    return row;
  }

  function randomDigits(n: number): string {
    let s = "";
    for (let i = 0; i < n; i++) s += Math.floor(Math.random() * 10).toString();
    return s;
  }

  function generateAccountNumbers(): { acc_num: string; route_num: string; card_num: string } {
    return {
      acc_num: randomDigits(10),
      route_num: randomDigits(9),
      card_num: randomDigits(16),
    };
  }

  const legacyAccounts = db
    .prepare(`SELECT id FROM accounts WHERE acc_num IS NULL OR acc_num = ''`)
    .all() as { id: number }[];
  for (const row of legacyAccounts) {
    const nums = generateAccountNumbers();
    db.prepare(`UPDATE accounts SET acc_num = ?, route_num = ?, card_num = ? WHERE id = ?`).run(
      nums.acc_num,
      nums.route_num,
      nums.card_num,
      row.id,
    );
  }

  db.prepare(
    "UPDATE users SET name = 'Demo User' WHERE username = 'user' AND (name IS NULL OR name = '')",
  ).run();
  db.prepare(
    "UPDATE users SET email = 'demo@example.com' WHERE username = 'user' AND (email IS NULL OR email = '')",
  ).run();

  const existing = db.prepare("SELECT id FROM users WHERE username = ?").get("user");
  if (!existing) {
    const result = db
      .prepare("INSERT INTO users (username, password, name, email, number, dob) VALUES (?, ?, ?, ?, ?, ?)")
      .run("user", "demo", "Demo User", "demo@example.com", "1234567890", 1777334661);
    const userId = result.lastInsertRowid;
    const a1 = generateAccountNumbers();
    const a2 = generateAccountNumbers();
    const checkingId = db
      .prepare("INSERT INTO accounts (user_id, name, balance, acc_num, route_num, card_num) VALUES (?, ?, ?, ?, ?, ?)")
      .run(userId, "Checking", 1432.95, a1.acc_num, a1.route_num, a1.card_num).lastInsertRowid;
    const savingsId = db
      .prepare("INSERT INTO accounts (user_id, name, balance, acc_num, route_num, card_num) VALUES (?, ?, ?, ?, ?, ?)")
      .run(userId, "Savings", 5500, a2.acc_num, a2.route_num, a2.card_num).lastInsertRowid;

    const insertTxn = db.prepare(
      "INSERT INTO transactions (account_id, amount, vendor_name, category, date) VALUES (?, ?, ?, ?, unixepoch('now', ?))",
    );
    const seedTxns: { acc: number | bigint; amount: number; vendor: string; category: string; daysAgo: number }[] = [
      { acc: checkingId, amount: 1850.0, vendor: "Direct Deposit - Acme Co.", category: "Income", daysAgo: 1 },
      { acc: checkingId, amount: -68.2, vendor: "Trader Joe's", category: "Groceries", daysAgo: 2 },
      { acc: checkingId, amount: -45.0, vendor: "Shell", category: "Gas", daysAgo: 4 },
      { acc: checkingId, amount: -5.95, vendor: "Starbucks", category: "Food", daysAgo: 5 },
      { acc: checkingId, amount: -12.4, vendor: "Chipotle", category: "Food", daysAgo: 8 },
      { acc: checkingId, amount: -79.99, vendor: "Comcast", category: "Utilities", daysAgo: 12 },
      { acc: checkingId, amount: -1200.0, vendor: "Apartment Rent", category: "Housing", daysAgo: 15 },
      { acc: checkingId, amount: 1850.0, vendor: "Direct Deposit - Acme Co.", category: "Income", daysAgo: 16 },
      { acc: checkingId, amount: -55.0, vendor: "T-Mobile", category: "Utilities", daysAgo: 20 },
      { acc: savingsId, amount: 500.0, vendor: "Transfer from Checking", category: "Transfer", daysAgo: 7 },
      { acc: savingsId, amount: 4.12, vendor: "Interest", category: "Income", daysAgo: 30 },
    ];
    for (const t of seedTxns) {
      insertTxn.run(t.acc, t.amount, t.vendor, t.category, `-${t.daysAgo} days`);
    }
  }

  const counts = {
    users: (db.prepare("SELECT COUNT(*) AS n FROM users").get() as { n: number }).n,
    accounts: (db.prepare("SELECT COUNT(*) AS n FROM accounts").get() as { n: number }).n,
    transactions: (db.prepare("SELECT COUNT(*) AS n FROM transactions").get() as { n: number }).n,
    budgets: (db.prepare("SELECT COUNT(*) AS n FROM budgets").get() as { n: number }).n,
  };
  dbLog.info("Database ready", counts);

  const app = express();
  // app.use(express.text());
  app.use(express.json({type: "application/json",}));

  app.use((req: Request, res: Response, next: NextFunction) => {
    const reqId = randomUUID().slice(0, 8);
    const start = process.hrtime.bigint();
    req.reqId = reqId;
    req.log = httpLog.child(reqId);

    httpLog.info("-> request", {
      id: reqId,
      method: req.method,
      path: req.path,
      ip: req.ip,
      body: req.body && Object.keys(req.body).length ? req.body : undefined,
    });

    res.on("finish", () => {
      const ms = Number(process.hrtime.bigint() - start) / 1e6;
      const level = res.statusCode >= 500 ? "error" : res.statusCode >= 400 ? "warn" : "info";
      httpLog[level]("<- response", {
        id: reqId,
        method: req.method,
        path: req.path,
        status: res.statusCode,
        ms: Number(ms.toFixed(2)),
      });
    });

    next();
  });

  app.post("/api/login", (req, res) => {
    const { email, password } = req.body as LoginRequest;
    const user = db
      .prepare("SELECT * FROM users WHERE email = ? AND password = ?")
      .get(email, password) as User | undefined;
    if (!user) {
      req.log.warn("login failed", { email });
      return res.status(401).json({ error: "Invalid credentials" });
    }
    res.json(hydrateUser(user));
  });

  app.post("/api/signup", (req, res) => {
    const { username, password, name, email, number, dob } = req.body as SignupRequest;
    if (!username || !password || !name || !email) {
      return res.status(400).json({ error: "username, password, name, and email are required" });
    }
    const taken = db.prepare("SELECT id FROM users WHERE username = ?").get(username);
    if (taken) return res.status(409).json({ error: "Username already taken" });
    const emailTaken = db.prepare("SELECT id FROM users WHERE email = ?").get(email);
    if (emailTaken) return res.status(409).json({ error: "Email already in use" });

    const result = db
      .prepare("INSERT INTO users (username, password, name, email, number, dob) VALUES (?, ?, ?, ?, ?, ?)")
      .run(username, password, name, email, number, dob);
    const user: User = {
      id: Number(result.lastInsertRowid),
      username,
      name,
      email,
      number,
      dob,
      friend_numbers: [],
    };
    res.status(201).json(user);
  });

  app.get("/api/users/:email", (req, res) => {
    const user = db.prepare("SELECT * FROM users where email = ?").get(req.params.email) as User | undefined;
    if (!user) return res.status(404).json({ error: "Not found" });
    res.json(hydrateUser(user));
  })

  app.get("/api/users/:number", (req, res) => {
    res.json(hydrateUser(db.prepare("SELECT * FROM users where number = ?").get(req.params.number) as User))
  })

  app.get("/api/users/:userId/accounts", (req, res) => {
    const accounts = db
      .prepare("SELECT * FROM accounts WHERE user_id = ?")
      .all(req.params.userId) as Account[];
    res.json(accounts);
  });

  app.post("/api/users/:userId/accounts", (req, res) => {
    const { name, initial_balance } = req.body as CreateAccountRequest;
    if (!name) return res.status(400).json({ error: "name is required" });

    const user = db.prepare("SELECT id FROM users WHERE id = ?").get(req.params.userId);
    if (!user) return res.status(404).json({ error: "User not found" });

    const nums = generateAccountNumbers();
    const result = db
      .prepare(
        "INSERT INTO accounts (user_id, name, balance, acc_num, route_num, card_num) VALUES (?, ?, ?, ?, ?, ?)",
      )
      .run(req.params.userId, name, initial_balance ?? 0, nums.acc_num, nums.route_num, nums.card_num);

    db.transaction(() => {
      for (let i = 0; i < randomInt(4, 40); ++i) {
        db.prepare(
          "INSERT INTO transactions (account_id, amount, vendor_name, category) VALUES (?, ?, ?, ?)",
        ).run(result.lastInsertRowid, randomInt(-10000, 10000), `Company Inc.`, null);
      }
    })()

    const account = db.prepare("SELECT * FROM accounts WHERE id = ?").get(result.lastInsertRowid) as Account;
    res.status(201).json(account);
  });

  app.get("/api/accounts/:id", (req, res) => {
    const account = db.prepare("SELECT * FROM accounts WHERE id = ?").get(req.params.id) as Account | undefined;
    if (!account) return res.status(404).json({ error: "Not found" });
    res.json(account);
  });

  app.get("/api/accounts/by-num/:accNum", (req, res) => {
    const account = db
      .prepare("SELECT * FROM accounts WHERE acc_num = ?")
      .get(req.params.accNum) as Account | undefined;
    if (!account) return res.status(404).json({ error: "Not found" });
    res.json(account);
  });

  app.get("/api/accounts/:accountId/transactions", (req, res) => {
    const txns = db
      .prepare("SELECT * FROM transactions WHERE account_id = ? ORDER BY date DESC")
      .all(req.params.accountId) as Transaction[];
    res.json(txns);
  });

  app.get("/api/transactions/csv", (req, res) => {
    let {current_year, current_month, account_id, user_id} = req.query as unknown as {current_year: string, current_month: string, account_id?: string, user_id?: string}
    
    if (parseInt(current_month) < 1 || parseInt(current_month) > 12) {
      return res.json({ error: "Invalid Month" })
    }

    if (!account_id && !user_id) {
      return res.json({ error: "Missing one of account_id or user_id" });
    }

    let params = [`${current_year}-${current_month.padStart(2, '0')}-01`, `${current_year}-${current_month.padStart(2, '0')}-31`]
    if (account_id) {
      params.unshift(account_id)
    }
    // else {
    //   let accs = db.prepare("SELECT id from accounts where user_id = ?").all(user_id)
    //   params.unshift(accs.map(v => v.id).join())
    // }

    const txns = db
      .prepare(`SELECT * FROM transactions WHERE ${account_id ? "account_id = ?" : "account_id IN (" +
        db.prepare("SELECT id from accounts where user_id = ?").all(user_id).map(v => v.id).join()
      + ")"} AND date BETWEEN unixepoch(?) AND unixepoch(?) ORDER BY date DESC`)
      .all(...params) as Transaction[];
    
    res.json(txns.reduce((p, v) => `${p}\n${v.id},${v.amount},${v.vendor_name},${v.date}`, 'id,amount,vendor_name,date'));
  });

  app.get("/api/transactions/summary", (req, res) => {
    let {current_year, current_month, account_id, user_id} = req.query as unknown as {current_year: string, current_month: string, account_id?: string, user_id?: string}

    if (parseInt(current_month) < 1 || parseInt(current_month) > 12) {
      return res.json({ error: "Invalid Month" })
    }

    if (!account_id && !user_id) {
      return res.json({ error: "Missing one of account_id or user_id" });
    }

    let params = [`${current_year}-${current_month.padStart(2, '0')}-01`, `${current_year}-${current_month.padStart(2, '0')}-31`]
    if (account_id) {
      params.unshift(account_id)
    }

    const txns = db
      .prepare(`SELECT amount FROM transactions WHERE ${account_id ? "account_id = ?" : "account_id IN (" +
        db.prepare("SELECT id from accounts where user_id = ?").all(user_id).map(v => v.id).join()
      + ")"} AND date BETWEEN unixepoch(?) AND unixepoch(?)`)
      .all(...params) as { amount: number }[];

    const summary = txns.reduce((acc, t) => {
      if (t.amount > 0) acc.earned += t.amount;
      else acc.spent += -t.amount;
      return acc;
    }, { earned: 0, spent: 0 });

    res.json(summary);
  });
 
  app.post("/api/transfer", (req, res) => {
    const { from_account_id, to_user_num, to_account_id, amount } =
      req.body as TransferRequest;
    if (!from_account_id || (!to_user_num && !to_account_id) || !amount || amount <= 0) {
      return res.status(400).json({ error: "Invalid transfer" });
    }

    const from = db.prepare("SELECT * FROM accounts WHERE id = ?").get(from_account_id) as
      | Account
      | undefined;
    if (!from) return res.status(404).json({ error: "Source account not found" });
    if (from.balance < amount) return res.status(400).json({ error: "Insufficient funds" });

    let to: Account | undefined
    if (to_user_num) {
      const to_user = db.prepare("SELECT * FROM users WHERE number = ?").get(to_user_num) as User |undefined
      if (!to_user) return res.status(404).json({error: "No user with that number"})
      to = db.prepare("SELECT * FROM accounts where user_id = ?").get(to_user.id) as Account | undefined
    } else {
      to = db.prepare("SELECT * FROM accounts where id = ?").get(to_account_id) as Account | undefined
    }
    // const to = to_account_id
    //   ? (db.prepare("SELECT * FROM accounts WHERE id = ?").get(to_account_id) as Account | undefined)
    //   : (db.prepare("SELECT * FROM accounts WHERE acc_num = ?").get(to_acc_num!) as Account | undefined);
    if (!to) return res.status(404).json({ error: "Destination account not found" });

    const transfer = db.transaction(() => {
      db.prepare("UPDATE accounts SET balance = balance - ? WHERE id = ?").run(amount, from.id);
      db.prepare("UPDATE accounts SET balance = balance + ? WHERE id = ?").run(amount, to.id);
      db.prepare(
        "INSERT INTO transactions (account_id, amount, vendor_name, category) VALUES (?, ?, ?, ?)",
      ).run(from.id, -amount, `Transfer to ${to.name}`, null);
      db.prepare(
        "INSERT INTO transactions (account_id, amount, vendor_name, category) VALUES (?, ?, ?, ?)",
      ).run(to.id, amount, `Transfer from ${from.name}`, null);
    });

    transfer();
    res.json({ success: true });
  });

  app.get("/api/users/:userId/budgets", (req, res) => {
    const budgets = db
      .prepare("SELECT * FROM budgets WHERE user_id = ?")
      .all(req.params.userId) as Budget[];
    res.json(budgets);
  });

  app.post("/api/users/:userId/budgets", (req, res) => {
    const { category, monthly_limit } = req.body as CreateBudgetRequest;
    if (!category || monthly_limit == null || monthly_limit < 0) {
      return res.status(400).json({ error: "category and non-negative monthly_limit are required" });
    }

    const user = db.prepare("SELECT id FROM users WHERE id = ?").get(req.params.userId);
    if (!user) return res.status(404).json({ error: "User not found" });

    try {
      const result = db
        .prepare("INSERT INTO budgets (user_id, category, monthly_limit) VALUES (?, ?, ?)")
        .run(req.params.userId, category, monthly_limit);
      const budget = db.prepare("SELECT * FROM budgets WHERE id = ?").get(result.lastInsertRowid) as Budget;
      res.status(201).json(budget);
    } catch (e: any) {
      const msg = String(e?.code ?? e?.message ?? "");
      if (msg.includes("UNIQUE") || msg.includes("constraint")) {
        return res.status(409).json({ error: "Budget for this category already exists" });
      }
      throw e;
    }
  });

  app.put("/api/budgets/:id", (req, res) => {
    const { category, monthly_limit } = req.body as UpdateBudgetRequest;
    const budget = db.prepare("SELECT * FROM budgets WHERE id = ?").get(req.params.id) as
      | Budget
      | undefined;
    if (!budget) return res.status(404).json({ error: "Not found" });

    const next = {
      category: category ?? budget.category,
      monthly_limit: monthly_limit ?? budget.monthly_limit,
    };
    db.prepare("UPDATE budgets SET category = ?, monthly_limit = ? WHERE id = ?").run(
      next.category,
      next.monthly_limit,
      req.params.id,
    );
    const updated = db.prepare("SELECT * FROM budgets WHERE id = ?").get(req.params.id) as Budget;
    res.json(updated);
  });

  app.delete("/api/budgets/:id", (req, res) => {
    const result = db.prepare("DELETE FROM budgets WHERE id = ?").run(req.params.id);
    if (result.changes === 0) return res.status(404).json({ error: "Not found" });
    res.json({ success: true });
  });

  app.use((err: Error, req: Request, res: Response, _next: NextFunction) => {
    httpLog.error("unhandled error", {
      id: req.reqId,
      method: req.method,
      path: req.path,
      message: err.message,
      stack: err.stack,
    });
    if (!res.headersSent) res.status(500).json({ error: "Internal server error" });
  });

  return { app };
}
