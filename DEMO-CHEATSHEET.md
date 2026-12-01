# 🎯 PassGuard — DevSecOps Demo Cheat Sheet

## Pitch (say first)
> "I built a small password-strength app, but the real project is the **secure automated pipeline** around it: every `git push` is automatically checked for **secrets, bugs, and vulnerabilities** before anything is published."

## CI/CD in one breath
- **CI** = every push → robot **builds + tests** the code.
- **CD** = if it passes → robot **packages + publishes** it (Docker image).
- **DevSecOps** = security checks **block bad code automatically**.
- The robot = **GitHub Actions**, defined in `.github/workflows/ci.yml`.

---

## The Pipeline — 3 stages (runs top→bottom, STOPS on first failure)

### 🔴 Stage 1 — Secret Scan · *Gitleaks*
- Scans all code **+ every past commit** for leaked passwords / keys / tokens.
- **Finds a secret → whole pipeline stops.**

### 🟡 Stage 2 — Build + Test + Quality · *Maven + SonarCloud*
1. **Builds** (compiles Java)
2. **Runs unit tests** (does it work?)
3. **SonarCloud** checks code quality & security (**Quality Gate**)
- **Fails if** a test fails OR the Quality Gate fails.

### 🟢 Stage 3 — Docker + Scan + Publish · *Trivy + Docker Hub*
1. **Builds** Docker image
2. **Tests** the container really runs (health + API call)
3. **Trivy** scans for vulnerabilities (CVEs)
4. **Pushes** to Docker Hub — **only on `main`**, never on a PR
- **Fails if** Trivy finds a **HIGH / CRITICAL** vulnerability.

---

## Security principles baked in (name-drop these)
- **🔒 Least privilege** — `permissions: contents: read` (pipeline can only read the repo).
- **📌 Pinned actions** — third-party tools locked to exact commit SHA → supply-chain safety.
- **🤫 Secrets via env vars** — never pasted into scripts or printed.
- **⛓️ Fail fast** — jobs chained with `needs:`; one failure stops everything after.
- **🚫 No publish on PRs** — image pushes only on real push to `main`.

## Runtime monitoring (after deploy)
- **Prometheus** collects metrics (`/actuator/prometheus`).
- **Grafana** dashboard: **PassGuard - Security & Health**.
- *"Security doesn't stop at deployment — I monitor the running app too."*

---

## HOW TO DEMO

**A — Successful run:**
1. GitHub → repo → **Actions** tab
2. Small change → `git commit` → `git push`
3. Watch 3 jobs go **green** in order
4. Open logs: secrets clean → tests pass → Trivy clean → image pushed
5. Show the image on **Docker Hub**

**B — Prove it BLOCKS (strongest move — you already did this):**
1. Git history shows `test: inject fake secret` → `fix: remove fake secret`.
2. Say: *"I committed a fake secret on purpose to prove the gate works."*
3. Show that run → **Stage 1 (Gitleaks) failed red → pipeline stopped.**
4. Show the fix commit → pipeline **passes green.**
5. → Proves the security gates genuinely block bad code.

---

## "What did YOU do?" answer
> "I wrote the pipeline as code in `ci.yml`, chained three security gates (secret scanning, code quality, vulnerability scanning), applied best practices (least privilege, pinned actions, safe secret handling), set up Docker publishing, and added Prometheus + Grafana monitoring. I tested the gates by deliberately injecting a secret and watching the pipeline block it."

---
**Best single demo = Option B** (the fake-secret block): proves the whole point of DevSecOps in 30 seconds.
