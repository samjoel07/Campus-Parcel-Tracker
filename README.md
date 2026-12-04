# IARE Campus Parcel Tracker

A full-stack campus mailroom and parcel tracking web application built for the **Institute of Aeronautical Engineering (IARE)**.

- **Frontend:** Pure HTML5 & CSS3 (zero JavaScript), server-rendered with Thymeleaf.
- **Backend:** Java 21, Spring Boot 3.3, Spring Data JPA, Spring Security (BCrypt + CSRF protection).
- **Databases:** H2 in-memory for local development (`dev` profile) and PostgreSQL for production (`prod` profile).

---

## Features

- **Public Parcel Search:** Students and staff can search by tracking number, recipient name (partial, case-insensitive), or roll/staff ID without logging in.
- **Privacy-First Public View:** Public parcel pages display only the tracking number, current status, and status history timeline (hiding recipient ID, email, and sender details).
- **Staff Parcel Registration:** Authenticated mailroom staff can register incoming parcels with server-side validation and automatic daily-resetting tracking numbers (`PKG-YYYYMMDD-0001`), safe under concurrent requests.
- **Strict Status Workflow:** Enforces forward-only transitions (`RECEIVED` -> `NOTIFIED` -> `OUT_FOR_DELIVERY` -> `DELIVERED`) with optional notes and full audit history.
- **Staff Management Dashboard:** Paginated parcel list with status filtering.

---

## Running in GitHub Codespaces (Zero Local Setup)

1. Push this repository to GitHub.
2. Click the green **Code** button -> **Codespaces** -> **Create codespace on main**.
3. Once the terminal opens, start the app:
   ```bash
   mvn spring-boot:run
   ```
4. Codespaces will automatically detect port `8080` and show a popup: **Open in Browser**. Click it to launch the app.
5. Run the automated tests anytime with:
   ```bash
   mvn test
   ```

### Default Dev Login Credentials
> **Security Warning:** These defaults are for local development (`dev` profile) ONLY. Never use them in production.

- **Login URL:** `/login`
- **Username:** `admin`
- **Password:** `iare-dev-admin`

In the `dev` profile, **8 sample parcels** are automatically seeded across all four statuses, and the H2 database console is available at `/h2-console` (JDBC URL: `jdbc:h2:mem:parceltrackerdb`, User: `sa`, Password: *(blank)*).

---

## Deploying to Render (Step-by-Step with Docker + PostgreSQL)

### Step 1: Create a PostgreSQL Database on Render
1. Log in to [Render](https://render.com) and click **New +** -> **PostgreSQL**.
2. Name it `iare-parcel-db`, choose the **Free** plan, and click **Create Database**.
3. Once created, open the database page and note these values under **Connections**:
   - **Hostname** (e.g., `dpg-xxxxx-a`)
   - **Port** (`5432`)
   - **Database** (e.g., `iare_parcel_db`)
   - **Username**
   - **Password**

### Step 2: Create the Web Service on Render
1. Click **New +** -> **Web Service** and connect your GitHub repository.
2. Render will automatically detect the `Dockerfile`. Set **Language / Runtime** to **Docker**.
3. Choose the **Free** instance type.
4. Under **Environment Variables**, add the following:

| Key | Value |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://<Hostname>:5432/<Database>` *(use the Internal Hostname from Step 1)* |
| `DB_USER` | `<Username from Step 1>` |
| `DB_PASSWORD` | `<Password from Step 1>` |
| `ADMIN_USERNAME` | Your chosen production admin username |
| `ADMIN_PASSWORD` | A strong, unique production password |

> **Important:** Render's dashboard shows a URL starting with `postgres://`. Spring Boot requires the JDBC prefix `jdbc:postgresql://` as shown in the table above.

5. Click **Create Web Service**. Render will build the Docker image and deploy your app.

### Free Tier Note
Render's Free Web Service tier **spins down (sleeps) after 15 minutes of inactivity**. The first request after sleeping may take 30-60 seconds to wake up; subsequent requests will be fast.
