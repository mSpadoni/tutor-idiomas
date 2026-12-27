---
description: "SDD · Implementa UNA tarea aprobada, con los tests primero"
mode: subagent
# OpenCode 1
permission:
  task:
    "*": deny
# OpenCode 2
permissions:
  - action: subagent
    resource: "*"
    effect: deny
---
Leé `.claude/agents/implementer.md` y seguí sus
instrucciones. Su configuración, entre los `---`, es de Claude Code:
no la uses.
