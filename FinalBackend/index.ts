import { parseArgs } from "util";
import Database from "better-sqlite3";
import { createApp, SqliteDb } from "./app.js";
import { createLogger } from "./logger.js";

const log = createLogger("app");

const { values } = parseArgs({
  args: process.argv.slice(2),
  options: {
    host: { type: "string", default: "0.0.0.0" },
    port: { type: "string", default: "3000" },
  },
});

const HOST = values.host!;
const PORT = parseInt(values.port!);

log.info("Starting server", { host: HOST, port: PORT, node: process.version });

const db = new Database("bank.db");
db.pragma("journal_mode = WAL");
db.pragma("foreign_keys = ON");

const { app } = createApp({ db: db as unknown as SqliteDb });

app.listen(PORT, HOST, () => {
  log.info(`Server running on http://${HOST}:${PORT}`);
});

process.on("unhandledRejection", (reason) => {
  log.error("unhandledRejection", { reason: String(reason) });
});
process.on("uncaughtException", (err) => {
  log.error("uncaughtException", { message: err.message, stack: err.stack });
});
