# Sales dashboard

Spring Boot 3 + Firestore + Chart.js. Manage sales, see revenue/order/product analytics, and forecast monthly revenue with linear regression.

## 1. Firebase setup
1. In the [Firebase console](https://console.firebase.google.com) create a project and enable **Firestore Database**.
2. Project settings → Service accounts → **Generate new private key**.
3. Save the file as `serviceAccountKey.json` in the project root (it is git-ignored), or set
   `FIREBASE_CREDENTIALS=/path/to/key.json`.

## 2. Run
```bash
mvn spring-boot:run
```
Open http://localhost:8080 and click **Load demo data** to populate ~14 months of sales.

Requires Java 17+ and Maven 3.8+. Tests: `mvn test`.

## REST API
| Method | Path | Purpose |
|---|---|---|
| GET | `/api/sales` | List sales (newest first) |
| GET | `/api/sales/{id}` | Get one sale |
| POST | `/api/sales` | Add a sale |
| PUT | `/api/sales/{id}` | Update a sale |
| DELETE | `/api/sales/{id}` | Delete a sale |
| POST | `/api/sales/demo` | Insert demo data |
| GET | `/api/analytics/summary` | Revenue, orders, units, average order value, top product |
| GET | `/api/analytics/products` | Units, orders and revenue per product |
| GET | `/api/analytics/monthly` | Revenue and orders per month |
| GET | `/api/analytics/forecast?months=3` | Linear-regression forecast (1–24 months) |

Sale JSON: `{"productName":"Wireless Mouse","category":"Accessories","customerName":"Asha","quantity":2,"unitPrice":799,"saleDate":"2026-12-01"}`

## How the forecast works
Monthly revenue (gaps filled with 0) is fitted as `revenue = intercept + slope × monthIndex` using least squares
(`util/LinearRegression.java`). Future months extend the index; negative predictions are clamped to 0.
The response includes slope, intercept and R² so you can judge how well the line fits.

## Structure
```
config/      FirebaseConfig      – Admin SDK + Firestore bean
model/       Sale                – Firestore document + validation
repository/  SaleRepository      – Firestore CRUD
service/     Sale / Analytics / Forecast services
controller/  REST endpoints
util/        LinearRegression
static/      index.html          – Chart.js dashboard
```
Currency is set by `CURRENCY` at the top of the script in `index.html` (default INR).
