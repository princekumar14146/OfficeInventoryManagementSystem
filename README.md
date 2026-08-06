# 🏢 Office Inventory Management System

> A full-stack web application for managing office purchase requests with role-based approval workflows.

---

## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [How to Run](#-how-to-run)
- [Demo Accounts](#-demo-accounts)
- [User Roles & Permissions](#-user-roles--permissions)
- [Features](#-features)
- [Order Lifecycle](#-order-lifecycle)
- [Key Business Rules](#-key-business-rules)
- [All Pages & Screens](#-all-pages--screens)
- [API Reference](#-api-reference)
- [Database](#-database)

---

## 📖 Project Overview

The **Office Inventory Management System** allows office staff to raise purchase requests for office supplies and equipment. An admin/creator raises an order request, and a Purchaser reviews, completes (with a transaction reference), or rejects it (with a note). Rejected orders can be amended and resubmitted by the creator.

**No payment module or external transaction processing is included** — the Purchaser simply records the offline transaction reference after physically processing the purchase.

---

## 🛠 Tech Stack

| Layer      | Technology                                              |
|------------|---------------------------------------------------------|
| Backend    | Java 17, Spring Boot 3.3.5, Spring Security 6, Lombok  |
| Auth       | JWT (JSON Web Token) — stateless authentication         |
| Database   | H2 (file-based, embedded — no installation needed)     |
| ORM        | Spring Data JPA + Hibernate                            |
| Frontend   | React 18, Vite, React Router v6, Axios                 |
| Styling    | Custom CSS with CSS variables, Inter font               |

---

## 📁 Project Structure

```
sshProject/
│
├── system/                          ← Java Spring Boot Backend (Port 8081)
│   ├── pom.xml
│   └── src/main/java/com/order/management/System/
│       ├── SystemApplication.java   ← Entry point
│       ├── config/
│       │   ├── SecurityConfig.java  ← JWT + CORS + Security config
│       │   └── DataInitializer.java ← Seeds demo users & orders on startup
│       ├── controller/
│       │   ├── AuthController.java  ← Login, Change Password
│       │   ├── OrderController.java ← All order operations
│       │   └── UserController.java  ← Current user profile
│       ├── service/
│       │   ├── AuthService.java
│       │   └── OrderService.java    ← All business logic lives here
│       ├── entity/
│       │   ├── User.java
│       │   ├── Order.java
│       │   └── OrderItem.java
│       ├── enums/
│       │   ├── UserRole.java        ← CREATOR, PURCHASER, ADMIN
│       │   └── OrderStatus.java     ← DRAFT, SUBMITTED, COMPLETED, REJECTED
│       ├── dto/                     ← Request/Response objects
│       ├── repository/              ← JPA repositories
│       ├── security/                ← JWT filter, UserDetailsService
│       └── exception/               ← Global error handler
│
└── frontend/                        ← React Frontend (Port 3000)
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── App.jsx                  ← Routes
        ├── index.css                ← All styling
        ├── api/
        │   └── api.js               ← Axios instance + all API calls
        ├── context/
        │   └── AuthContext.jsx      ← Auth state (user, login, logout)
        ├── components/
        │   ├── Navbar.jsx           ← Sidebar navigation
        │   ├── OrderTable.jsx       ← Reusable orders table
        │   ├── OrderForm.jsx        ← Create/Edit order form
        │   ├── StatusBadge.jsx      ← Status chip component
        │   └── ProtectedRoute.jsx   ← Route guard
        └── pages/
            ├── Login.jsx
            ├── Dashboard.jsx
            ├── Orders.jsx
            ├── OrderDetail.jsx
            ├── CreateOrder.jsx
            ├── EditOrder.jsx
            ├── Profile.jsx
            └── ChangePassword.jsx
```

---

## ✅ Prerequisites

Before running the project, make sure you have:

| Tool        | Version    | Check Command       |
|-------------|------------|---------------------|
| Java JDK    | 17 or above| `java -version`     |
| Maven       | 3.6+       | `mvn -version`      |
| Node.js     | 16+        | `node -v`           |
| npm         | 8+         | `npm -v`            |

> **No PostgreSQL or any external database needed.** The project uses H2 — a lightweight embedded database that creates its own file automatically.

---

## 🚀 How to Run

### Step 1 — Start the Backend

Open a terminal and run:

```bash
cd sshProject/system
mvn spring-boot:run
```

**What happens on first run:**
- H2 database file is auto-created at `system/data/inventorydb.mv.db`
- 4 demo users are seeded (alice, bob, charlie, diana)
- 4 sample orders are created (one in each status)
- Server starts on **http://localhost:8081**

You will see this in the logs when ready:
```
Started SystemApplication in X.XXX seconds
```

---

### Step 2 — Start the Frontend

Open a **second terminal** and run:

```bash
cd sshProject/frontend
npm install        ← Only needed the first time
npm run dev
```

Frontend starts on **http://localhost:3000**

---

### Step 3 — Open the App

Open your browser and go to:

```
http://localhost:3000
```

Login with any demo account (see below).

---

### Optional — View Database (H2 Console)

While the backend is running, open:

```
http://localhost:8081/h2-console
```

| Field    | Value                          |
|----------|--------------------------------|
| JDBC URL | `jdbc:h2:file:./data/inventorydb` |
| Username | `sa`                           |
| Password | `password`                     |

---

## 👤 Demo Accounts

All accounts use password: **`password123`**

| Username  | Password    | Role      | What they can do                              |
|-----------|-------------|-----------|-----------------------------------------------|
| `alice`   | password123 | CREATOR   | Create, edit, submit, resubmit orders         |
| `bob`     | password123 | CREATOR   | Create, edit, submit, resubmit orders         |
| `charlie` | password123 | PURCHASER | View all orders, complete or reject them      |
| `diana`   | password123 | ADMIN     | Everything — create orders + purchaser actions|

---

## 🔐 User Roles & Permissions

### CREATOR (alice, bob)
| Action                       | Allowed? |
|------------------------------|----------|
| Create a new order           | ✅ Yes   |
| Save order as Draft          | ✅ Yes   |
| Edit own DRAFT order         | ✅ Yes   |
| Edit own REJECTED order      | ✅ Yes   |
| Submit order to Purchaser    | ✅ Yes   |
| Resubmit a REJECTED order    | ✅ Yes   |
| Edit SUBMITTED order         | ❌ No    |
| Edit another user's order    | ❌ No    |
| Complete / Reject orders     | ❌ No    |
| See other creators' orders   | ❌ No    |

### PURCHASER (charlie)
| Action                               | Allowed? |
|--------------------------------------|----------|
| View all orders from all creators    | ✅ Yes   |
| Mark SUBMITTED order as Complete     | ✅ Yes   |
| Reject a SUBMITTED order             | ✅ Yes   |
| Create or edit orders                | ❌ No    |

### ADMIN (diana)
| Action                               | Allowed? |
|--------------------------------------|----------|
| All CREATOR actions                  | ✅ Yes   |
| All PURCHASER actions                | ✅ Yes   |
| View all orders                      | ✅ Yes   |

---

## ✨ Features

### 🔑 Authentication
- Secure JWT-based login
- Role-based routing — each user sees only what they're allowed to
- Session persists on page refresh (token stored in localStorage)
- Auto-redirect to login on token expiry
- Change password from profile page

### 📋 Order Management
- **Create Orders** with a title, description, expiry date, and multiple items
- **Each item** has a name, quantity, and optional notes
- **Save as Draft** — work in progress, not visible to Purchaser
- **Submit to Purchaser** — locks the order for creator, sends to Purchaser queue
- **Edit** draft or rejected orders before resubmitting
- **Resubmit** after a Purchaser rejects with a note

### 📊 Dashboard
- Welcome banner with user's name and role
- Stat cards: Total, Draft, Submitted, Completed, Rejected counts
- Status breakdown with animated progress bars
- Recent orders table (last 5)

### 📄 Orders List
- Full table view with status filter tabs (ALL / DRAFT / SUBMITTED / COMPLETED / REJECTED)
- Role-filtered: Creators see only their own, Purchasers see all
- Click any row to open full order detail

### 🔍 Order Detail
- Full order information: title, description, status, expiry, creator
- Items table with quantities and notes
- Transaction reference shown if COMPLETED
- Rejection note shown in red if REJECTED
- Context-aware action buttons based on role and status

### ✅ Purchaser Workflow
- **Mark as Complete** — requires entering a transaction reference number (the offline txn ID)
- **Reject** — requires entering a rejection note explaining why
- Both actions update the order status immediately

### 🔄 Reject & Resubmit (Optional Flow)
- Purchaser rejects → Creator sees rejection note
- Creator edits the order → changes items/details
- Creator resubmits → order goes back to SUBMITTED
- Purchaser reviews again

### 👤 Profile & Settings
- View personal details (name, username, email, role)
- Role description explaining what you can do
- Change password with validation

---

## 🔄 Order Lifecycle

```
                    ┌─────────┐
                    │  DRAFT  │ ← Creator saves without submitting
                    └────┬────┘
                         │ Creator submits
                         ▼
                   ┌───────────┐
                   │ SUBMITTED │ ← Waiting for Purchaser action
                   └─────┬─────┘
              ┌───────────┴───────────┐
              │                       │
              ▼                       ▼
       ┌───────────┐           ┌──────────┐
       │ COMPLETED │           │ REJECTED │ ← Creator can amend
       │ (with txn)│           │ (+ note) │
       └───────────┘           └────┬─────┘
                                    │ Creator edits & resubmits
                                    ▼
                              ┌───────────┐
                              │ SUBMITTED │ (again)
                              └───────────┘
```

---

## 📏 Key Business Rules

| Rule | Details |
|------|---------|
| **Item Uniqueness** | No two SUBMITTED orders can contain the same item name (case-insensitive). Duplicates in DRAFT are fine. |
| **Edit Restriction** | Only the order's creator can edit it. Only allowed when status is DRAFT or REJECTED. |
| **Submit Lock** | Once SUBMITTED, the creator cannot edit. Only Purchaser can act on it. |
| **Txn Reference Required** | Purchaser must provide a transaction reference to mark an order COMPLETE. |
| **Rejection Note Required** | Purchaser must provide a reason when rejecting an order. |
| **Role Enforcement** | All rules are enforced server-side (backend) — not just in the UI. |

---

## 🖥 All Pages & Screens

| Page             | URL                    | Who can access              |
|------------------|------------------------|-----------------------------|
| Login            | `/login`               | Everyone (public)           |
| Dashboard        | `/dashboard`           | All logged-in users         |
| Orders List      | `/orders`              | All logged-in users         |
| Order Detail     | `/orders/:id`          | Creator (own) / Purchaser / Admin |
| Create Order     | `/orders/new`          | CREATOR, ADMIN              |
| Edit Order       | `/orders/:id/edit`     | CREATOR (own, DRAFT/REJECTED only) |
| My Profile       | `/profile`             | All logged-in users         |
| Change Password  | `/change-password`     | All logged-in users         |

---

## 🌐 API Reference

### Auth
| Method | Endpoint                    | Description           | Auth Required |
|--------|-----------------------------|-----------------------|---------------|
| POST   | `/api/auth/login`           | Login with credentials| No            |
| POST   | `/api/auth/change-password` | Change password       | Yes           |

### Users
| Method | Endpoint       | Description           | Auth Required |
|--------|----------------|-----------------------|---------------|
| GET    | `/api/users/me`| Get current user info | Yes           |

### Orders
| Method | Endpoint                      | Description                     | Role          |
|--------|-------------------------------|---------------------------------|---------------|
| GET    | `/api/orders`                 | List orders (role-filtered)     | All           |
| POST   | `/api/orders`                 | Create new order                | CREATOR/ADMIN |
| GET    | `/api/orders/{id}`            | Get order details               | All           |
| PUT    | `/api/orders/{id}`            | Update draft/rejected order     | CREATOR/ADMIN |
| POST   | `/api/orders/{id}/submit`     | Submit order to Purchaser       | CREATOR/ADMIN |
| POST   | `/api/orders/{id}/complete`   | Mark order as complete          | PURCHASER/ADMIN|
| POST   | `/api/orders/{id}/reject`     | Reject order with note          | PURCHASER/ADMIN|
| POST   | `/api/orders/{id}/resubmit`   | Resubmit rejected order         | CREATOR/ADMIN |

### Example — Login Request
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "password": "password123"}'
```

### Example — Create Order
```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Office Stationery",
    "description": "Monthly supplies",
    "expiryDate": "2027-06-30",
    "items": [
      { "itemName": "A4 Paper", "quantity": 10, "notes": "80gsm" },
      { "itemName": "Blue Pens", "quantity": 5 }
    ]
  }'
```

---

## 🗄 Database

The project uses **H2** — a lightweight Java embedded database. No installation required.

| Property       | Value                                    |
|----------------|------------------------------------------|
| Type           | File-based (persists between restarts)   |
| File location  | `system/data/inventorydb.mv.db`          |
| Auto-created   | Yes — on first startup                   |
| Console URL    | http://localhost:8081/h2-console         |
| JDBC URL       | `jdbc:h2:file:./data/inventorydb`        |
| Username       | `sa`                                     |
| Password       | `password`                               |

### Tables
| Table        | Description                              |
|--------------|------------------------------------------|
| `users`      | All users with role and hashed password  |
| `orders`     | All purchase orders with status          |
| `order_items`| Line items belonging to each order       |

---

## 🔒 Security

- **Passwords** are stored as BCrypt hashes (never plain text)
- **JWT tokens** expire after 24 hours
- **CORS** configured to allow only `http://localhost:3000`
- **All API endpoints** (except `/api/auth/login`) require a valid JWT
- **Role checks** enforced server-side on every request
- **H2 console** available only in development mode

---

## 📝 Notes

- The H2 database file survives restarts — your data is not lost when you stop the backend
- To **reset all data**, delete `system/data/inventorydb.mv.db` and restart — demo data will be re-seeded
- Backend logs show login credentials on first startup — check your IntelliJ console
- The Vite proxy in `vite.config.js` forwards all `/api/*` requests from port 3000 to port 8081 automatically
