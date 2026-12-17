# Windows / IntelliJ IDEA setup

## 1. Create the MySQL database

Install and start MySQL 8. In Navicat, open `database/schema.sql` from
the project folder and execute it. The script creates the `fengwu_exhibit`
database and the tables used by the project.

## 2. Configure and run the backend

Open the project in IntelliJ IDEA and load `backend/pom.xml` as a Maven project.
Set the Project SDK to Java 21.

In the `ExhibitApplication` run configuration, set **Active profiles** to
`mysql`. Set the environment variable `DB_PASSWORD` to the password for your
local MySQL account. The default database URL and username are
`jdbc:mysql://localhost:3306/fengwu_exhibit...` and `root`; optionally override
them with `DB_URL` and `DB_USERNAME`.

Run `ExhibitApplication`. Spring Boot updates the entity-backed tables and
loads demonstration products and role accounts on startup.

Demo login accounts:

| Role | Username | Password |
| --- | --- | --- |
| Administrator | `admin` | `Admin@123` |
| Merchant | `merchant` | `Merchant@123` |
| Customer | `customer` | `User@123` |

These are local demo credentials. Change them before exposing the app publicly.

The default profile uses an in-memory H2 database for a quick demo. Select the
`mysql` profile to use the MySQL database created above.

## 3. Run the frontend

In the IDEA terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

The login screen routes each demo account to the administrator dashboard,
merchant workspace, or customer storefront. The role-based screens are for
project demonstration; API authorization should be added before production use.
