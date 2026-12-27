// Lo ejecuta Claude Code cada vez que termina un subagente.
// Guarda una línea en .agentops/runs.jsonl con datos del trabajo,
// sin código ni conversación.
import { appendFileSync, existsSync, mkdirSync, readFileSync } from "node:fs";
import { join } from "node:path";

const folder = join(process.env.CLAUDE_PROJECT_DIR ?? process.cwd(), ".agentops");
const runsFile = join(folder, "runs.jsonl");

const readJsonLines = (path) =>
  existsSync(path)
    ? readFileSync(path, "utf8").split("\n").filter(Boolean).map((line) => JSON.parse(line))
    : [];

// Un mensaje puede ocupar varias líneas del historial: se cuenta una sola vez.
function sumTokens(entries) {
  const usageByMessage = new Map();
  for (const { message } of entries) {
    if (message?.usage) usageByMessage.set(message.id, message.usage);
  }
  const total = { entrada: 0, salida: 0, cache: 0 };
  for (const usage of usageByMessage.values()) {
    total.entrada += (usage.input_tokens ?? 0) + (usage.cache_creation_input_tokens ?? 0);
    total.salida += usage.output_tokens ?? 0;
    total.cache += usage.cache_read_input_tokens ?? 0;
  }
  return total;
}

function findToolCalls(entries) {
  const calls = new Map();
  for (const { message } of entries) {
    if (!Array.isArray(message?.content)) continue;
    for (const block of message.content) {
      if (block.type === "tool_use") calls.set(block.id, block);
    }
  }
  return [...calls.values()];
}

function buildRun(event) {
  const previousRuns = readJsonLines(runsFile);

  // Si el mismo agente siguió trabajando, solo se cuenta lo nuevo.
  const lastEnd = previousRuns.filter((run) => run.id === event.agent_id).at(-1)?.fin ?? "";
  const entries = readJsonLines(event.agent_transcript_path)
    .filter((entry) => entry.timestamp && entry.timestamp > lastEnd);

  const toolCalls = findToolCalls(entries);
  const handback = toolCalls.findLast((call) => call.name === "SubagentHandback");
  const report = [handback?.input?.message, event.last_assistant_message].filter(Boolean).join("\n");

  const record = [...report.matchAll(/REGISTRO:\s*spec\s+(\d+)\s*·\s*([^\n`*]+)/gi)].at(-1);
  const spec = record?.[1] ?? null;
  const trabajo = record?.[2].trim() ?? null;

  const inicio = entries.at(0)?.timestamp ?? new Date().toISOString();
  const fin = entries.at(-1)?.timestamp ?? inicio;

  return {
    id: event.agent_id,
    agente: event.agent_type,
    spec,
    trabajo,
    vuelta: 1 + previousRuns.filter(
      (run) => run.agente === event.agent_type && run.spec === spec && run.trabajo === trabajo,
    ).length,
    veredicto: report.match(/VEREDICTO:\s*(APROBADO|CAMBIOS NECESARIOS)/i)?.[1].toUpperCase() ?? null,
    motivo: report.match(/MOTIVO:\s*([^\n`*]+)/i)?.[1].trim().toLowerCase() ?? null,
    inicio,
    fin,
    segundos: Math.round((Date.parse(fin) - Date.parse(inicio)) / 1000),
    tokens: sumTokens(entries),
    herramientas: toolCalls.length,
  };
}

// Si el registro falla, se anota el error y el agente sigue igual.
try {
  mkdirSync(folder, { recursive: true });
  const run = buildRun(JSON.parse(readFileSync(0, "utf8")));
  appendFileSync(runsFile, JSON.stringify(run) + "\n");
} catch (error) {
  mkdirSync(folder, { recursive: true });
  appendFileSync(join(folder, "errores.log"), `${new Date().toISOString()} ${error.message}\n`);
}
