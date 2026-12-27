// Resume .agentops/runs.jsonl.
// Uso: node .claude/agentops/resumir.mjs [número de spec]
import { existsSync, readFileSync } from "node:fs";

const runsFile = ".agentops/runs.jsonl";
const requestedSpec = process.argv[2];

const allRuns = existsSync(runsFile)
  ? readFileSync(runsFile, "utf8").split("\n").filter(Boolean).map((line) => JSON.parse(line))
  : [];
const runs = requestedSpec
  ? allRuns.filter((run) => Number(run.spec) === Number(requestedSpec))
  : allRuns;

if (runs.length === 0) {
  console.log("No hay ejecuciones registradas" + (requestedSpec ? ` de la spec ${requestedSpec}.` : "."));
  process.exit();
}

function groupBy(list, getKey) {
  const groups = new Map();
  for (const item of list) {
    const key = getKey(item);
    groups.set(key, [...(groups.get(key) ?? []), item]);
  }
  return groups;
}

const sum = (list, getValue) => list.reduce((total, item) => total + getValue(item), 0);
const newTokens = (run) => run.tokens.entrada + run.tokens.salida;
const format = (number) => number.toLocaleString("es-AR");
const minutes = (list) => format(Math.round(sum(list, (run) => run.segundos) / 6) / 10);
const name = (run) => `spec ${run.spec ?? "?"} · ${run.trabajo ?? "sin identificar"}`;

console.log(`# ${requestedSpec ? `Spec ${requestedSpec}` : "Todas las specs"}\n`);
console.log(`- Ejecuciones: ${runs.length}`);
console.log(`- Tiempo de los agentes: ${minutes(runs)} min`);
console.log(`- Tokens nuevos: ${format(sum(runs, newTokens))}`);
console.log(`- Tokens releídos de la caché: ${format(sum(runs, (run) => run.tokens.cache))}`);

console.log("\n## Por agente");
for (const [agent, list] of groupBy(runs, (run) => run.agente)) {
  console.log(`- ${agent}: ${list.length} ejecuciones, ${minutes(list)} min, ${format(sum(list, newTokens))} tokens`);
}

const reviews = runs.filter((run) => run.veredicto);
if (reviews.length > 0) {
  console.log("\n## Revisiones");
  const byWork = groupBy(reviews, name);
  const approvedFirst = [...byWork.values()].filter((list) => list[0].veredicto === "APROBADO");
  console.log(`- Aprobadas en la primera vuelta: ${approvedFirst.length} de ${byWork.size}`);
  for (const [work, list] of byWork) {
    console.log(`- ${work}: ${list.length} revisiones, última: ${list.at(-1).veredicto.toLowerCase()}`);
  }

  const rejected = reviews.filter((run) => run.veredicto !== "APROBADO");
  if (rejected.length > 0) {
    console.log("\n## Motivos de rechazo");
    const reasons = [...groupBy(rejected, (run) => run.motivo ?? "sin indicar")];
    for (const [reason, list] of reasons.sort((a, b) => b[1].length - a[1].length)) {
      console.log(`- ${reason}: ${list.length}`);
    }
  }
}

console.log("\n## Ejecuciones con más tokens");
for (const run of [...runs].sort((a, b) => newTokens(b) - newTokens(a)).slice(0, 3)) {
  console.log(`- ${run.agente}, ${name(run)}, vuelta ${run.vuelta}: ${format(newTokens(run))}`);
}
