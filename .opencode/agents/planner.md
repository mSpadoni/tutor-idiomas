---
description: "SDD · Redacta la spec, el plan y las tareas. No escribe código"
mode: subagent
# OpenCode 1
permission:
  edit:
    "*": deny
    "specs/**": allow
  bash:
    "*": deny
  task:
    "*": deny
# OpenCode 2
permissions:
  - action: edit
    resource: "*"
    effect: deny
  - action: edit
    resource: "specs/**"
    effect: allow
  - action: shell
    resource: "*"
    effect: deny
  - action: subagent
    resource: "*"
    effect: deny
---
Leé `.claude/agents/planner.md` y seguí sus
instrucciones. Su configuración, entre los `---`, es de Claude Code:
no la uses.
