# FoodApp (Full-Stack .NET - Hackathon MVP)

## What you get
- Spring Boot backend (MySQL, JWT auth, Swagger/OpenAPI, secured orders + inventory updates)
- React frontend (browse catalog, cart, checkout/payment popup, order history + cancel)

## Prerequisites
- Java 17
- Maven
- Node.js 18+
- MySQL 8+

## 1) Database setup (MySQL)
1. Create a database named `foodapp`
2. Ensure credentials match (defaults are used below):
   - `DB_USER=root`
   - `DB_PASSWORD=root`
3. (Optional but recommended) Set a strong JWT secret via environment variable `JWT_SECRET`

Default `application.yml` uses:
- `DB_URL=jdbc:mysql://localhost:3306/foodapp?useSSL=false&serverTimezone=UTC`

## 2) Run Backend
Open a terminal in this repo folder:
```powershell
cd backend
mvn spring-boot:run
```
- Backend runs on `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Demo account (seeded automatically):
- Email: `demo@foodapp.com`
- Password: `Demo1234!`

## 3) Run Frontend
In another terminal:
```powershell
cd frontend
npm install
npm run dev
```
- Frontend runs on `http://localhost:5173`

## Demo checklist (judge-friendly)
1. Login
2. Browse brand/category/restaurant and add items to cart
3. Checkout (select payment method popup)
4. Place order -> order becomes `CONFIRMED` and inventory decrements
5. Go to Orders -> cancel -> order becomes `CANCELLED` and inventory is restored

