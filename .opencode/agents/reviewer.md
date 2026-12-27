---
description: "SDD · Revisa la spec y valida el código RF por RF. No modifica nada"
mode: subagent
# OpenCode 1
permission:
  edit:
    "*": deny
  bash:
    "*": ask
    "mvn -f backend test*": allow
    "mvn -f backend verify*": allow
    "git diff*": allow
    "git status*": allow
  task:
    "*": deny
# OpenCode 2
permissions:
  - action: edit
    resource: "*"
    effect: deny
  - action: shell
    resource: "*"
    effect: ask
  - action: shell
    resource: "mvn -f backend test*"
    effect: allow
  - action: shell
    resource: "mvn -f backend verify*"
    effect: allow
  - action: shell
    resource: "git diff*"
    effect: allow
  - action: shell
    resource: "git status*"
    effect: allow
  - action: subagent
    resource: "*"
    effect: deny
---
Leé `.claude/agents/reviewer.md` y seguí sus
instrucciones. Su configuración, entre los `---`, es de Claude Code:
no la uses.
