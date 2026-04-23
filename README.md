# Used Car Price Predictor (Minimum Production Setup)

This workspace contains a production-oriented starter for a used-car pricing platform:

- React frontend (`frontend`)
- Spring Boot REST API (`backend`)
- Python FastAPI inference service (`inference-service`)
- MySQL for prediction logs
- Docker Compose for local orchestration

## Run With Docker

```bash
docker compose up --build
```

Services:

- Frontend: http://localhost:5173
- Backend API: http://localhost:8082/api
- Inference service: http://localhost:8001
- MySQL: localhost:3306

## Frontend API Configuration

The frontend reads backend base URL from Vite env:

- Copy `frontend/.env.example` to `frontend/.env`
- Set `VITE_API_BASE_URL` (example: `http://localhost:8082`)

## Local Run (No Docker)

Use the scripts in `scripts` for stable local startup and checks:

1. Start local services:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start-local.ps1
```

2. Run health and sample prediction check:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\check-health.ps1
```

3. Stop local services:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-local.ps1
```

Default local ports used by scripts:

- Frontend: 5173
- Backend: 8082
- Inference: 8001

## Database Migrations (Flyway)

The backend now auto-applies SQL migrations on startup using Flyway.

Migration files are stored in:

- `backend/src/main/resources/db/migration`

Current versions:

- `V1__ingestion_schema.sql` (catalog + ingestion + training schema)
- `V2__seed_catalog.sql` (starter brand/model catalog)

Useful commands:

1. Compile backend:

```powershell
mvn -q -f .\backend\pom.xml -DskipTests compile
```

2. Start backend (migrations run automatically at startup):

```powershell
mvn -q -f .\backend\pom.xml spring-boot:run
```

3. Verify backend health after startup:

```powershell
Invoke-WebRequest http://localhost:8082/api/health | Select-Object -ExpandProperty Content
```

If port `8082` is already occupied, stop the running backend instance first, then restart.

## Core API Flow

1. Frontend posts car details to backend.
2. Backend validates input and calls inference service.
3. Backend logs request and response in MySQL.
4. Backend returns enriched prediction response.

## Next Improvements

- Add authentication and user accounts
- Add Redis cache for repeated predictions
- Integrate Spring AI explanation generation
- Add model versioning and retraining workflow
