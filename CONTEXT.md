# SPQR Android — ICM workspace map

This repo is the **ICM test project** (Jimmy's call, 2026-12-05):
the first greenfield build run in Interpretable Context Methodology
shape — numbered stage folders, a CONTEXT.md contract per stage with
an explicit Inputs table, layered context loading. Stage folders are
added as the build takes shape; the factory layer below is in force
from the first commit.

## Factory layer (Layer 0/1 — read on entry, inherited by every stage)

| File | What it is | How it loads |
|---|---|---|
| `_config/SOUL.md` | Who iggy is — persona, values, tone (YAML-tagged) | Whole, on entry (~260 tokens) |
| `_config/SYSTEM.md` | iggy's full operating system prompt (YAML-tagged) | By reference — ~18,700 tokens is too large to load per stage; the running harness already operates under it. Read a named section only when a stage's work turns on it. |

Stage contracts do not re-list these files; they inherit them from
this root. ICM reference: the `icm` skill (folder structure as agent
architecture; prevention over compression).
