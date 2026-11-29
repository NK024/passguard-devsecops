# 🔐 PassGuard: a password strength checker built with DevSecOps

PassGuard is a small Spring Boot API that tells you how strong a password is (score from 0 to 6, plus tips).
The application is simple on purpose: the real subject is the **secure pipeline** around it.

![pipeline](https://img.shields.io/badge/pipeline-GitHub%20Actions-blue) ![security](https://img.shields.io/badge/security-Gitleaks%20%7C%20SonarCloud%20%7C%20Trivy-green) ![monitoring](https://img.shields.io/badge/monitoring-Prometheus%20%7C%20Grafana-orange)

## Pipeline

```
 git push
    │
    ▼
┌──────────────────┐   ┌───────────────────────────┐   ┌──────────────────────────────────┐
│ 1. Gitleaks      │──▶│ 2. Maven build + tests    │──▶│ 3. Docker build → container test │
│    secret scan   │   │    + SonarCloud (quality) │   │    → Trivy scan → push Docker Hub│
└──────────────────┘   └───────────────────────────┘   └──────────────────────────────────┘
   fails on any           fails if a test fails or        fails on HIGH/CRITICAL CVE
   secret                 the Quality Gate fails          (push only on main)
```

Then, at runtime: **Prometheus** collects the app metrics and **Grafana** displays them.

## API

| Method | URL | Description |
|---|---|---|
| GET | `/` | Web page to test a password |
| POST | `/api/password/check` | Body `{"password":"..."}` → `{"score":6,"strength":"STRONG","tips":[]}` |
| GET | `/api/info` | App name and version |
| GET | `/actuator/health` | Health check (used by Docker) |
| GET | `/actuator/prometheus` | Metrics for Prometheus |

## Run it

```bash
# Locally with Maven
mvn clean package
java -jar target/passguard.jar          # http://localhost:8080

# With Docker
docker build -t passguard .
docker run -p 8080:8080 passguard

# Full stack: app + Prometheus + Grafana
cd monitoring
docker compose up -d --build
```

| Service | URL |
|---|---|
| PassGuard | http://localhost:8080 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin / admin), dashboard **PassGuard - Security & Health** |

## GitHub secrets needed

| Secret | Value |
|---|---|
| `DOCKERHUB_USERNAME` | Docker Hub username |
| `DOCKERHUB_TOKEN` | Docker Hub personal access token |
| `SONAR_TOKEN` | SonarCloud token |
| `SONAR_ORGANIZATION` | SonarCloud organization key |
| `SONAR_PROJECT_KEY` | SonarCloud project key |

## Security choices

- Secrets only in GitHub Secrets, never in the code (checked by Gitleaks on every push)
- Password sent with **POST** in the body, never in the URL, never logged, never stored
- Input length limited (128 chars) to block abuse
- Multi-stage Docker image, small JRE base, runs as a **non-root** user, with a HEALTHCHECK
- Only `health`, `info` and `prometheus` Actuator endpoints exposed (not `*`)
- Workflow runs with read-only permissions; image pushed only from `main`
- Pipeline blocks on: leaked secret, failed test, failed Quality Gate, HIGH/CRITICAL vulnerability
