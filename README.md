# Bank-Test

金融商品喜好紀錄系統，提供使用者新增、查詢、編輯、刪除喜好金融商品功能。
![demo](demo/demo.png)
## Framework

- **後端**：Spring Boot 3.5 / Java 17 / JDBC / PostgreSQL
- **前端**：Vue 3 / Vite
- **資料庫**：PostgreSQL 16（Docker）
- **測試**：JUnit 5 / Testcontainers

## 環境需求

- Java 17
- Node.js 20+
- Docker

## 啟動方式

### 1. 資料庫

```bash
cp .env.example .env
docker compose up -d
```

### 2. 後端

```bash
cd backend
./mvnw spring-boot:run
```

預設啟動於 `http://localhost:8080`，Swagger UI 於 `/swagger-ui.html`。

### 3. 前端

```bash
cd frontend
npm install
npm run dev
```

測試使用 Testcontainers 自動啟動 PostgreSQL 容器，需要 Docker 運行中。