// Tiny leveled logger. Writes to stdout with timestamp + level + scope.
// Set LOG_LEVEL=debug|info|warn|error|silent (default: debug).

type Level = "debug" | "info" | "warn" | "error";

const LEVELS: Record<Level, number> = { debug: 10, info: 20, warn: 30, error: 40 };

// Resolved on each call so tests can flip LOG_LEVEL before the first log.
function threshold(): number {
  const lvl = process.env.LOG_LEVEL;
  if (lvl === "silent") return Number.POSITIVE_INFINITY;
  return LEVELS[(lvl as Level) ?? "debug"] ?? LEVELS.debug;
}

const RESET = "\x1b[0m";
const COLORS: Record<Level, string> = {
  debug: "\x1b[90m", // grey
  info: "\x1b[36m", // cyan
  warn: "\x1b[33m", // yellow
  error: "\x1b[31m", // red
};

// Redact values that look like secrets before they hit stdout.
const SECRET_KEYS = new Set(["password", "token", "authorization", "card_num"]);
function redact(value: unknown): unknown {
  if (value == null) return value;
  if (Array.isArray(value)) return value.map(redact);
  if (typeof value === "object") {
    const out: Record<string, unknown> = {};
    for (const [k, v] of Object.entries(value)) {
      out[k] = SECRET_KEYS.has(k.toLowerCase()) ? "[redacted]" : redact(v);
    }
    return out;
  }
  return value;
}

function fmt(level: Level, scope: string, msg: string, meta?: unknown): string {
  const ts = new Date().toISOString();
  const color = COLORS[level];
  const base = `${color}${ts} ${level.toUpperCase().padEnd(5)}${RESET} [${scope}] ${msg}`;
  if (meta === undefined) return base;
  try {
    return `${base} ${JSON.stringify(redact(meta))}`;
  } catch {
    return `${base} [unserializable meta]`;
  }
}

export function createLogger(scope: string) {
  const log = (level: Level, msg: string, meta?: unknown) => {
    if (LEVELS[level] < threshold()) return;
    const out = fmt(level, scope, msg, meta);
    if (level === "error" || level === "warn") console.error(out);
    else console.log(out);
  };
  return {
    debug: (msg: string, meta?: unknown) => log("debug", msg, meta),
    info: (msg: string, meta?: unknown) => log("info", msg, meta),
    warn: (msg: string, meta?: unknown) => log("warn", msg, meta),
    error: (msg: string, meta?: unknown) => log("error", msg, meta),
    child: (childScope: string) => createLogger(`${scope}:${childScope}`),
  };
}

export type Logger = ReturnType<typeof createLogger>;
