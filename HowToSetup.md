# PropSphere - Installation & Deployment Guide

This comprehensive guide walks you through deploying **PropSphere** across multiple deployment environments:
- **Target 1: Docker & Docker Compose** (Fastest, zero-dependency deployment)
- **Target 2: Ubuntu/Debian Linux VPS** (Production standalone deployment with systemd & Nginx reverse proxy)
- **Target 3: Local Developer Machine** (Windows / macOS / Linux clean machine setup)

---

## 📋 Prerequisites & System Requirements

| Component | Minimum Specification | Recommended Specification |
| :--- | :--- | :--- |
| **Operating System** | Ubuntu 20.04+, Debian 11+, Windows 10/11, macOS | Ubuntu 22.04 / 24.04 LTS |
| **CPU** | 1 vCPU / Core | 2+ vCPU / Cores |
| **RAM** | 2 GB | 4 GB+ |
| **Disk Space** | 5 GB available SSD | 15 GB+ SSD |
| **Java Runtime** | Eclipse Temurin JDK 21.0.13+ | OpenJDK / Temurin 21 LTS |
| **Build Tool** | Apache Maven 3.9+ (Wrapper `./mvnw` included) | Bundled Maven Wrapper |
| **Database** | MySQL Server 8.4.13 LTS+ / MariaDB 10.5+ | MySQL Server 8.4.13 LTS |
| **Network** | Internet access during initial build/dependency download & runtime Bootstrap CDN | High-speed broadband |
| **Containerization** | Docker Engine 24+ & Docker Compose v2+ | Docker Engine 26+ |

---

## 🐳 Target 1: Docker & Docker Compose (Recommended)

Docker Compose deploys the complete stack—including MySQL `8.4.13` LTS (isolated on the internal `propsphere-net` bridge network; schema created and migrated automatically from an empty database by Flyway `V1`–`V2` under Hibernate `ddl-auto=validate`) and the Spring Boot `4.2.0` web container—in a single command. `database/schema.sql` is retained solely as a documented reference snapshot.

### Step 1: Extract the Archive & Copy `.env` (Mandatory First Step)
```bash
cd /path/to/extracted/archive

# Copy the canonical environment template FIRST (compose fails fast if required secrets are missing):
cp .env.example .env

# Edit .env and replace all __REPLACE_WITH_*__ placeholders (MYSQL_ROOT_PASSWORD, DB_PASSWORD, DEFAULT_ADMIN_PASSWORD).
# DEFAULT_ADMIN_PASSWORD must be 12+ characters with at least three character types, and cannot be a common value or username.
# In prod profile, startup aborts when this requirement is not met.
nano .env
```

### Step 2: Launch Containers
```bash
# Build and run in detached mode:
docker compose up -d --build
```

### Step 4: (Optional, Non-Production Only) Load Demo Dataset
`docker-compose.yml` does not mount `database/schema.sql` or `database/seed.sql`, letting Flyway manage schema creation cleanly without seeding demo accounts in production. Once the `app` container finishes initial Flyway migration, if you are launching a **local or staging demo**, import `database/seed.sql` manually:
```bash
docker compose exec -T db mysql -u root -p"$MYSQL_ROOT_PASSWORD" propsphere_db < database/seed.sql
```
*(Delete or rotate all demo accounts prior to production cutover.)*

### Step 5: Verify Deployment
```bash
docker-compose ps
docker-compose logs -f app
```

Once the application reports `Started TakWebApplication in X.XXX seconds`, access the application in your browser:
👉 **`http://your-server-ip:8081/`** (or `http://localhost:8081/`)

---

## 🖥️ Target 2: Ubuntu/Debian Linux VPS Deployment

Follow these steps to deploy on a clean Ubuntu 22.04/24.04 LTS server with MySQL, systemd, and an Nginx reverse proxy with HTTPS/SSL.

### Step 1: Update Server Packages
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y curl wget git unzip ufw nginx
```

### Step 2: Install Java 21 (Eclipse Temurin)
```bash
# Add Adoptium repository for Temurin JDK 21:
wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo apt-key add -
echo "deb https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt update
sudo apt install -y temurin-21-jdk

# Verify Java installation:
java -version
```

### Step 3: Install & Configure MySQL 8
```bash
# Install MySQL server:
sudo apt install -y mysql-server

# Secure installation:
sudo mysql_secure_installation

# Log into MySQL:
sudo mysql -u root -p
```

Inside the MySQL prompt, execute:
```sql
CREATE DATABASE propsphere_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'propsphere_user'@'localhost' IDENTIFIED BY 'your_secure_password_here';
GRANT ALL PRIVILEGES ON propsphere_db.* TO 'propsphere_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### Step 4: (Optional, Non-Production Only) Seed Demo Data After First Boot
Flyway (`Project/src/main/resources/db/migration/`) creates the schema automatically when the application boots against the empty `propsphere_db` database. *(For reference, `database/schema.sql` holds a documented SQL snapshot matching V1 + V2.)* If preparing a non-production demo after the first startup, import optional demo rows:
```bash
# Optional (local/staging demo ONLY after app starts & runs Flyway):
mysql -u propsphere_user -p propsphere_db < database/seed.sql
```

### Step 5: Package the Application
```bash
cd Project

# Build production JAR using the bundled Maven wrapper:
chmod +x ./mvnw
./mvnw clean package -DskipTests

# Verify JAR creation in target/ directory:
ls -la target/*.jar
```

### Step 6: Create Dedicated Service User & App Directory
```bash
sudo useradd -r -s /bin/false propsphere
sudo mkdir -p /opt/propsphere/uploads
sudo cp target/*.jar /opt/propsphere/propsphere.jar
sudo chown -R propsphere:propsphere /opt/propsphere
```

### Step 7: Configure Environment Variables
Create the production environment file `/opt/propsphere/.env`:
```bash
sudo nano /opt/propsphere/.env
```
Add the following content:
```ini
SERVER_PORT=8081
SPRING_PROFILES_ACTIVE=prod
DB_HOST=localhost
DB_PORT=3306
DB_NAME=propsphere_db
DB_USER=propsphere_user
DB_PASSWORD=your_secure_password_here
APP_UPLOAD_DIR=/opt/propsphere/uploads/
```
Secure the file:
```bash
sudo chmod 600 /opt/propsphere/.env
sudo chown propsphere:propsphere /opt/propsphere/.env
```

### Step 8: Set Up systemd Service
Create `/etc/systemd/system/propsphere.service`:
```ini
[Unit]
Description=PropSphere SaaS Web Application
After=syslog.target network.target mysql.service

[Service]
Type=simple
User=propsphere
Group=propsphere
WorkingDirectory=/opt/propsphere
EnvironmentFile=/opt/propsphere/.env
ExecStart=/usr/bin/java -XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -jar /opt/propsphere/propsphere.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```
Enable and start the service:
```bash
sudo systemctl daemon-reload
sudo systemctl enable propsphere
sudo systemctl start propsphere
sudo systemctl status propsphere
```

### Step 9: Configure Nginx Reverse Proxy with Free SSL
Create `/etc/nginx/sites-available/propsphere`:
```nginx
server {
    server_name yourdomain.com www.yourdomain.com;

    client_max_body_size 100M;

    location / {
        proxy_pass http://127.0.0.1:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```
Enable the site:
```bash
sudo ln -s /etc/nginx/sites-available/propsphere /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

Install free Let's Encrypt SSL:
```bash
sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d yourdomain.com -d www.yourdomain.com
```

---

## 💻 Target 3: Clean Machine Local Developer Setup

### Windows
1. Verify **JDK 21 LTS** (`21.0.13+`) is installed: `java -version`. *(Requires internet access on first run to fetch Maven dependencies).*
2. Verify **MySQL Server 8.4 LTS+** (or `8.0.41+`) is installed and running on port `3306`.
3. Create the empty database (Flyway runs `V1__init_schema.sql` & `V2__add_fk_indexes_and_constraints.sql` automatically on first boot; `database/schema.sql` is a documented reference copy):
   ```powershell
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS propsphere_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
   ```
   *(Optional dev/staging demo only, after first app boot: `mysql -u root -p propsphere_db < database\seed.sql`)*
4. Copy the canonical environment configuration (automatically imported by Spring Boot via `spring.config.import=optional:file:.env[.properties],optional:file:../.env[.properties]`):
   ```powershell
   copy .env.example .env
   ```
   Edit `.env` to set your `DB_USER`, `DB_PASSWORD`, and `DEFAULT_ADMIN_PASSWORD`.
5. Build, enforce lockfile (`lockfile.json` verification), run unit tests, and launch from `Project/`:
   ```powershell
   cd Project
   .\mvnw.cmd -B clean verify
   .\mvnw.cmd spring-boot:run
   ```
   *(If you modify `pom.xml`, regenerate the lockfile with `.\mvnw.cmd io.github.chains-project:maven-lockfile:generate`.)*
6. Open your browser: `http://localhost:8081/`.

### macOS / Linux
1. Verify **JDK 21 LTS** (`21.0.13+`) and **MySQL Server 8.4 LTS+** are installed *(internet access required on first Maven run)*.
2. Create the empty database (Flyway automatically executes `V1`–`V2` migrations on first boot; `database/schema.sql` is a documented reference copy):
   ```bash
   mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS propsphere_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
   ```
   *(Optional dev/staging demo only, after first app boot: `mysql -u root -p propsphere_db < database/seed.sql`)*
3. Copy the canonical environment configuration and set strong passwords:
   ```bash
   cp .env.example .env
   ```
   *(Spring Boot auto-loads `.env` via `spring.config.import`, or you may `set -a && source .env && set +a` before running.)*
4. Build, validate `lockfile.json`, run unit tests, and launch from `Project/`:
   ```bash
   cd Project
   chmod +x ./mvnw
   ./mvnw -B clean verify
   ./mvnw spring-boot:run
   ```
   *(Regenerate `lockfile.json` after any dependency change via `./mvnw io.github.chains-project:maven-lockfile:generate`.)*
5. Open your browser: `http://localhost:8081/`.

---

## 👑 First Admin Login & Setup

1. Open your browser at `http://your-server-ip:8081/` (or `https://yourdomain.com/`).
2. Sign in with the **`DEFAULT_ADMIN_USERNAME`** and **`DEFAULT_ADMIN_PASSWORD`** configured in your `.env` file.
3. In the `prod` profile, first-time login automatically redirects to `/change-password` to enforce password rotation before opening the **SuperAdmin Command Center** (`/admin/dashboard`).

---

## 🎨 White-Label Branding & Country Customization

PropSphere features a live white-label administration panel allowing buyers to rebrand and localize the system in real time without touching source code or restarting the application:

### 1. 1-Click Country Localization
In the SuperAdmin dashboard:
1. Locate the **"Global Localization & Regional Presets"** section.
2. Select your client's target country from the dropdown (e.g., **United States, United Kingdom, UAE, Canada, Australia, Germany, Saudi Arabia, Singapore, India, Bangladesh**).
3. Click **"Apply Country Preset"**.
4. The system instantly switches:
   - Default currency code & symbol (`USD $`, `GBP £`, `AED AED`, `CAD CA$`, etc.)
   - Area metric unit (`sqft` vs `sqm`)
   - Pre-seeds metropolitan cities for property searches

### 2. Agency Name & Platform Rebranding
1. In the **"Agency Settings & Monetization"** form:
   - **Agency Name**: Change to your client's business name (e.g. *"Apex Living Global"*).
   - **Support Email**: Set client support email (e.g. *"support@apexliving.com"*).
   - **Commission Percentage**: Set agency brokerage commission on leases (e.g. `5.0%` or `10.0%`).
2. Click **"Save Global Settings"**. All portal headers, lease agreements, and invoices update immediately across all user sessions.

### 3. Transport & Relocation Fleet Rate Tuning
1. In the **"Relocation Logistics Rates"** section:
   - Configure base fares for **Small Truck**, **Medium Truck**, and **Large Van**.
   - Configure **Per-Worker Hourly Rate** and **Per-Km Distance Surcharge**.
   - Configure **Platform Fleet Commission** (e.g. `10.0%`).
2. Click **"Update Fleet Rates"**.

---

## ❓ Troubleshooting & FAQ

### Port 8081 is already in use
Change the port in your `.env` file:
```ini
SERVER_PORT=8082
```
or run directly with:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"
```

### Database Connection Refused
- Ensure MySQL service is running: `sudo systemctl status mysql`.
- Verify database credentials in `.env` match MySQL user grants.
- If using Docker, ensure the `db` container passed its health check: `docker-compose ps`.

### Image Upload Issues (File Size Limits)
PropSphere supports high-resolution mobile photos up to 50MB per file and 100MB per batch request. Ensure the directory specified by `APP_UPLOAD_DIR` has read/write permissions for the application user (`chmod 755 uploads/`).
