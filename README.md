8/6/26, 3:19 PM
🏢 Office Inventory Management System
A full-stack web application for managing office p
urchase req
uests with role-based approval
workflows.
📌 Table of Contents
Project Overview
Tech Stack
Project Stru
cture
Prereq
uisites
How to R
un
Demo Accounts
User Roles & Permissions
Features
Order Lifecycle
Key Business R
ules
All Pages & Screens
API Reference
Database
📖 Project Overview
file:///tmp/readme
_
export.html 1/16
The Office Inventory Management System allows office staff to raise p
urchase req
uests for office
su
pplies and eq
uipment. An admin/creator raises an order req
uest, and a Purchaser reviews,
completes (with a transaction reference), or rejects it (with a note). Rejected orders can be amended
and resub
mitted b
y the creator.
No payment module or external transaction processing is included — the Purchaser simply
records the offline transaction reference after physically processing the p
urchase.
🛠 Tech Stack
Layer Technology
BackendJava 17, Spring Boot 3.3.5, Spring Security 6, Lombok
AuthJWT (JSON Web Token) — stateless authentication
Database H2 (file-based, embedded — no installation needed)
O
R
M Spring Data JPA + Hibernate
FrontendReact 18, Vite, React Router v6, Axios
Styling Custom CSS with CSS variables, Inter font
📁 Project Stru
cture
sshProject/
8/6/26, 3:19 PM
file:///tmp/readme
_
export.html 2/16
8/6/26, 3:19 PM
│
├── system/ ← Java Spring Boot Backend (Port 8081)
│ ├── pom.xml
│ └── src/main/java/com/order/management/System/
│ ├── SystemApplication.java ← Entry point
│ ├── config/
│ │ ├── SecurityConfig.java ← JWT + CORS + Security config
│ │ └── DataInitializer.java ← Seeds demo users & orders on startup
│ ├── controller/
│ │ ├── AuthController.java ← Login, Change Password
│ │ ├── OrderController.java ← All order operations
│ │ └── UserController.java ← Current user profile
│ ├── service/
│ │ ├── AuthService.java
│ │ └── OrderService.java ← All business logic lives here
│ ├── entity/
│ │ ├── User.java
│ │ ├── Order.java
│ │ └── OrderItem.java
│ ├── enums/
│ │ ├── UserRole.java ← CREATOR, PURCHASER, ADMIN
│ │ └── OrderStatus.java ← DRAFT, SUBMITTED, COMPLETED, REJECTED
│ ├── dto/ ← Request/Response objects
│ ├── repository/ ← JPA repositories
│ ├── security/ ← JWT filter, UserDetailsService
│ └── exception/ ← Global error handler
│
└── frontend/ ← React Frontend (Port 3000)
├── package.json
├── vite.config.js
└── src/
├── App.jsx ← Routes
├── index.css ← All styling
├── api/
│ └── api.js ← Axios instance + all API calls
├── context/
│ └── AuthContext.jsx ← Auth state (user, login, logout)
├── components/
│ ├── Navbar.jsx ← Sidebar navigation
│ ├── OrderTable.jsx ← Reusable orders table
│ ├── OrderForm.jsx ← Create/Edit order form
│ ├── StatusBadge.jsx ← Status chip component
file:///tmp/readme
_
export.html 3/16
│ └── ProtectedRoute.jsx ← Route guard
└── pages/
├── Login.jsx
├── Dashboard.jsx
├── Orders.jsx
├── OrderDetail.jsx
├── CreateOrder.jsx
├── EditOrder.jsx
├── Profile.jsx
└── ChangePassword.jsx
✅ Prereq
uisites
Before running the project, make sure you have:
Tool Version Check Command
Java JDK 17 or above java -version
Maven 3.6+ mvn -version
Node.js 16+ node -v
npm 8+ npm -v
No PostgreSQL or any external database needed. The project uses H2 — a lightweight
embedded database that creates its own file automatically.
8/6/26, 3:19 PM
file:///tmp/readme
_
export.html 4/16
8/6/26, 3:19 PM
🚀 How to R
un
Step 1 — Start the Backend
Open a terminal and run:
cd sshProject/system
mvn spring-boot:run
What happens on first run:
H2 database file is auto-created at system/data/inventorydb.mv.db
4 demo users are seeded (alice, bob
, charlie, diana)
4 sample orders are created (one in each status)
Server starts on http://localhost:8081
You
will see this in the logs when ready
:
Started SystemApplication in X.XXX seconds
Step 2 — Start the Frontend
Open a second terminal and run:
file:///tmp/readme
_
export.html 5/16
8/6/26, 3:19 PM
cd sshProject/frontend
npm install ← Only needed the first time
npm run dev
Frontend starts on http://localhost:3000
Step 3 — Open the App
Open your browser and go to:
http://localhost:3000
Login with any demo account (see below).
Optional — View Database (H2 Console)
While the backend is running, open:
http://localhost:8081/h2-console
file:///tmp/readme
_
export.html 6/16
8/6/26, 3:19 PM
Field Value
JDBC U
Username sa
Password password
R
L jdbc:h2:file:./data/inventorydb
👤 Demo Accounts
All accounts use password: password123
Username PasswordRole What they can do
alice password123 CREATO
R Create, edit, sub
mit, resub
mit orders
bob password123 CREATO
R Create, edit, sub
mit, resub
mit orders
charlie password123 PU
RCHASER View all orders, complete or reject them
diana password123 ADMIN Everything — create orders + p
urchaser actions
🔐 User Roles & Permissions
CREATO
R (alice, bob)
file:///tmp/readme
_
export.html 7/16
8/6/26, 3:19 PM
Action Allowed?
Create a new order ✅ Yes
Save order as Draft ✅ Yes
Edit own DRAFT order ✅ Yes
Edit own REJECTED order ✅ Yes
Sub
mit order to Purchaser ✅ Yes
Resub
mit a REJECTED order ✅ Yes
Edit SUBMITTED order ❌ No
Edit another user's order ❌ No
Complete / Reject orders ❌ No
See other creators' orders ❌ No
PU
RCHASER (charlie)
Action Allowed?
View all orders from all creators ✅ Yes
Mark SUBMITTED order as Complete ✅ Yes
Reject a SUBMITTED order ✅ Yes
Create or edit orders ❌ No
ADMIN (diana)
Action Allowed?
All CREATO
R actions ✅ Yes
All PU
RCHASER actions ✅ Yes
View all orders ✅ Yes
file:///tmp/readme
_
export.html 8/16
8/6/26, 3:19 PM
✨ Features
🔑 Authentication
Secure JWT-based login
Role-based routing — each user sees only what they're allowed to
Session persists on page refresh (token stored in localStorage)
Auto-redirect to login on token expiry
Change password from profile page
📋 Order Management
Create Orders with a title, description, expiry date, and m
ultiple items
Each item has a name, q
uantity, and optional notes
Save as Draft — work in progress, not visible to Purchaser
Sub
mit to Purchaser — locks the order for creator, sends to Purchaser q
ueue
Edit draft or rejected orders before resub
mitting
Resub
mit after a Purchaser rejects with a note
📊 Dashboard
Welcome banner with user's name and role
Stat cards: Total, Draft, Sub
mitted, Completed, Rejected counts
Status breakdown with animated progress bars
Recent orders table (last 5)
📄 Orders List
Full table view with status filter tabs (ALL / DRAFT / SUBMITTED / CO
Role-filtered: Creators see only their own, Purchasers see all
MPLETED / REJECTED)
Click any row to open full order detail
file:///tmp/readme
_
export.html 9/16
8/6/26, 3:19 PM
🔍
Order Detail
Full order information: title, description, status, expiry, creator
Items table with q
uantities and notes
Transaction reference shown if CO
MPLETED
Rejection note shown in red if REJECTED
Context-aware action buttons based on role and status
✅ Purchaser Workflow
Mark as Complete — req
uires entering a transaction reference nu
Reject — req
uires entering a rejection note explaining why
Both actions u
pdate the order status immediately
mber (the offline txn ID)
🔄 Reject & Resub
mit (Optional Flow)
Purchaser rejects → Creator sees rejection note
Creator edits the order → changes items/details
Creator resub
mits → order goes back to SUBMITTED
Purchaser reviews again
👤 Profile & Settings
View personal details (name, username, email, role)
Role description explaining what you
can do
Change password with validation
🔄 Order Lifecycle
file:///tmp/readme
_
export.html 10/16
8/6/26, 3:19 PM
┌─────────┐
│ DRAFT │ ← Creator saves without submitting
└────┬────┘
│ Creator submits
▼
┌───────────┐
│ SUBMITTED │ ← Waiting for Purchaser action
└─────┬─────┘
┌───────────┴───────────┐
│ │
▼ ▼
┌───────────┐ ┌──────────┐
│ COMPLETED │ │ REJECTED │ ← Creator can amend
│ (with txn)│ │ (+ note) │
└───────────┘ └────┬─────┘
│ Creator edits & resubmits
▼
┌───────────┐
│ SUBMITTED │ (again)
└───────────┘
📏 Key Business R
ules
R
ule Details
Item Uniq
ueness Edit Restriction Sub
mit Lock No two SUBMITTED orders can contain the same item name (case-
insensitive). Du
plicates in DRAFT are fine.
Only the order's creator can edit it. Only allowed when status is DRAFT or
REJECTED.
Once SUBMITTED, the creator cannot edit. Only Purchaser can act on it.
file:///tmp/readme
_
export.html 11/16
8/6/26, 3:19 PM
R
ule Details
Txn Reference
Req
uired
Rejection Note
Req
uired
Purchaser m
CO
MPLETE.
Purchaser m
Role Enforcement ust provide a transaction reference to mark an order
ust provide a reason when rejecting an order.
All rules are enforced server-side (backend) — not just in the UI.
🖥 All Pages & Screens
PageU
R
L Who can access
Login /login Everyone (p
ublic)
Dashboard /dashboard All logged-in users
Orders List /orders All logged-in users
Order Detail /orders/:id Creator (own) / Purchaser / Admin
Create Order /orders/new CREATO
R, ADMIN
Edit Order /orders/:id/edit CREATO
R (own, DRAFT/REJECTED only)
My Profile /profile All logged-in users
Change Password /change-password All logged-in users
🌐 API Reference
file:///tmp/readme
_
export.html 12/16
8/6/26, 3:19 PM
Auth
Method Endpoint Description Auth Req
uired
POST /api/auth/loginLogin with credentials No
POST /api/auth/change-password Change password Yes
Users
Method Endpoint Description Auth Req
uired
GET /api/users/me Get current user info Yes
Orders
Method Endpoint DescriptionRole
GET /api/ordersList orders (role-filtered) All
POST /api/orders Create new order CREATO
R/ADMIN
GET /api/orders/{id} Get order details All
PUT /api/orders/{id} Update draft/rejected order CREATO
R/ADMIN
POST /api/orders/{id}/submit Sub
mit order to Purchaser CREATO
R/ADMIN
POST /api/orders/{id}/completeMark order as complete PU
RCHASER/ADMIN
POST /api/orders/{id}/rejectReject order with note PU
RCHASER/ADMIN
POST /api/orders/{id}/resubmitResub
mit rejected order CREATO
R/ADMIN
Example — Login Req
uest
curl -X POST http://localhost:8081/api/auth/login \
file:///tmp/readme
_
export.html 13/16
8/6/26, 3:19 PM
-H "Content-Type: application/json" \
-d '{"username": "alice", "password": "password123"}'
Example — Create Order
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
🗄 Database
The project uses H2 — a lightweight Java embedded database. No installation req
uired.
Property Value
Type File-based (persists between restarts)
File location system/data/inventorydb.mv.db
Auto-created Yes — on first startu
p
file:///tmp/readme
_
export.html 14/16
Property Value
Console U
R
L http://localhost:8081/h2-console
JDBC U
R
L jdbc:h2:file:./data/inventorydb
Username sa
Password password
Tables
Table Description
users All users with role and hashed password
orders All p
urchase orders with status
order_itemsLine items belonging to each order
🔒 Security
Passwords are stored as BCrypt hashes (never plain text)
JWT tokens expire after 24 hours
CO
RS configured to allow only http://localhost:3000
All API endpoints (except /api/auth/login ) req
uire a valid JWT
Role checks enforced server-side on every req
uest
H2 console available only in development mode
8/6/26, 3:19 PM
file:///tmp/readme
_
export.html 15/16
8/6/26, 3:19 PM
📝 Notes
The H2 database file survives restarts — your data is not lost when you stop the backend
To reset all data, delete system/data/inventorydb.mv.db and restart — demo data will be re-seeded
Backend logs show login credentials on first startu
p — check your IntelliJ console
The Vite proxy in vite.config.js forwards all /api/* req
uests from port 3000 to port 8081
automatically
file:///tmp/readme
_
export.html 16/16
