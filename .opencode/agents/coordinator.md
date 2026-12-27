---
description: "SDD · Dirige el flujo completo con planner, implementer y reviewer"
mode: primary
# OpenCode 1
permission:
  edit:
    "*": deny
  bash:
    "*": deny
  task:
    "*": deny
    "planner": allow
    "implementer": allow
    "reviewer": allow
# OpenCode 2
permissions:
  - action: edit
    resource: "*"
    effect: deny
  - action: shell
    resource: "*"
    effect: deny
  - action: subagent
    resource: "*"
    effect: deny
  - action: subagent
    resource: "planner"
    effect: allow
  - action: subagent
    resource: "implementer"
    effect: allow
  - action: subagent
    resource: "reviewer"
    effect: allow
---
Leé `.claude/agents/coordinator.md` y seguí sus
instrucciones. Su configuración, entre los `---`, es de Claude Code:
no la uses.
