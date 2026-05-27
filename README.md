# SHIELD

Програмний модуль для оцінювання стійкості схеми керування доступом
в інформаційних системах за набором формалізованих метрик.

Тема кваліфікаційної роботи: «Методика оцінювання стійкості схеми керування доступом
в інформаційних системах».

## Можливості

- Конструктор RBAC/DAC/MAC/ABAC схем (суб'єкти, ресурси, ієрархія ролей)
- Інтерактивна матриця прав доступу з 5 діями (READ/WRITE/EXECUTE/DELETE/ADMIN)
- Конфігурація SoD конфліктів (несумісних пар прав)
- Візуалізація графу доступу (React Flow)
- Розрахунок 6 метрик стійкості:
  - **M1** — Надмірність привілеїв
  - **M2** — Глибина ескалації
  - **M3** — Порушення SoD
  - **M4** — Зв'язність критичних ресурсів
  - **M5** — Відхилення від мінімальних привілеїв
  - **M6** — Індекс привілейованості
- Загальна оцінка від 0 до 100, рівень стійкості (HIGH/MEDIUM/LOW)
- Радар-діаграма метрик (Recharts)
- Генерація PDF-звіту (iText 7) з рекомендаціями

## Стек

- **Backend**: Java 21, Spring Boot 3.2, Spring Security + JWT, JPA/Hibernate, PostgreSQL, iText 7
- **Frontend**: React 18, Vite, TypeScript, TanStack Query, Zustand, TailwindCSS, React Flow, Recharts
- **Інфраструктура**: Docker Compose

## Запуск

### Через Docker (рекомендовано)

```bash
docker-compose up --build
```

Інтерфейс:  http://localhost:80
API:        http://localhost:8080

### Локально

```bash
# Backend
cd backend
mvn spring-boot:run

# Frontend
cd frontend
npm install
npm run dev   # http://localhost:5173
```

База даних PostgreSQL має бути доступна на `localhost:5432` з обліковими даними з `application.yml`.

## Тестовий акаунт

```
demo / demo123
```

При першому запуску автоматично створюється демо-система «Інформаційна система університету»
з 5 суб'єктами, 6 ресурсами та 2 SoD конфліктами для демонстрації.

## Структура

```
shield/
├── backend/        — Spring Boot, REST API, метрики оцінювання, генерація PDF
├── frontend/       — React SPA з UAF-брендингом
└── docker-compose.yml
```
