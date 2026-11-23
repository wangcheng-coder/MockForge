# Development setup

## Backend
```bash
cd backend
mvn spring-boot:run
```

## Frontend
```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api` and `/m` to `http://localhost:8080`.
