# PropertyFlow

**A real-time real estate management platform for Pakistani agencies.**

PropertyFlow helps small and medium real estate agencies manage listings, clients, leads, property visits, deals and agent commissions from one web application. The server enforces the agency's business rules: visits cannot clash, a property cannot be sold twice, leads follow a fixed path, and commission is calculated by property type. Agents see status changes and new client matches live, and every property appears on an interactive city map.

## Team Members
* **Javeria Lodhi** (09-131242-033)
* **Minahil Khurshid Chaudhry** (09-131242-045)

Semester project for **Software Construction (SEL-311)**, Department of Software Engineering, Bahria University, H-11 Campus, Islamabad. Instructor: Engr. Saad Mazhar Khan.

---

## Features
* **Properties:** add, edit, search, filter and archive listings (house, flat, shop, plaza, plot, file) with area in square feet, marla or kanal.
* **Clients and leads:** client records with budget and preferences; leads move through a fixed stage order.
* **Visits:** book visits with automatic clash detection for both the agent and the property.
* **Deals:** record a sale, reserve the property, calculate commission and let the admin approve or reject.
* **Smart matching:** new properties are matched to client preferences by type, city, budget, area and distance.
* **Live notifications:** server-sent events push matches, visit and deal updates to the bell icon without refreshing.
* **Map view:** every listing is shown on a Leaflet map (OpenStreetMap) with colours by status.
* **Admin tools:** approve agent accounts, approve deals, and set commission rates and the agent share.

## Business Rules
| Rule | Summary |
|---|---|
| BR1 | A visit cannot overlap another visit of the same agent or the same property. |
| BR2 | Only available properties can be booked or reserved. |
| BR3 | Leads follow the order New, Contacted, Visit Scheduled, Negotiation, then Closed Won or Closed Lost. |
| BR4 | A deal reserves the property; approving it marks the property Sold, rejecting it makes it Available again. |
| BR5 | Commission depends on property type (default 2% residential, 2.5% commercial, 1.5% plot) and is split between agent and agency (default 50/50). The admin can change both. |
| BR6 | Agents see and edit only their own records; admins see everything. |
| BR7 | Matching scores a client's preferences against available properties. |
| BR8 | Area units are converted using a configurable marla size. |

## Tech Stack
* Java 21, Spring Boot, Spring Security, Spring Data JPA (Hibernate)
* MySQL
* Thymeleaf, Bootstrap 5, Bootstrap Icons
* Server-Sent Events, Leaflet with OpenStreetMap
* JUnit 5 and Mockito

## Architecture
Layered design: Thymeleaf pages and JavaScript, Spring MVC and REST controllers, services that hold the business rules, Spring Data repositories, and MySQL. The `Property` class is abstract with `ResidentialProperty`, `CommercialProperty` and `Plot` subclasses, and each one calculates its own commission rate. Diagrams are in the `docs/` folder.

## Getting Started

### Requirements
* JDK 21
* MySQL 8 running on `localhost:3306`

### Setup
1. Create the database:
   ```sql
   CREATE DATABASE propertyflow;
   ```
2. Create a file named `local.properties` in the project root (it is ignored by Git):
   ```properties
   spring.datasource.password=your_mysql_password
   app.admin.email=admin@propertyflow.com
   app.admin.password=choose_an_admin_password
   ```
   The database user defaults to `root`; change `spring.datasource.username` in `application.properties` if yours is different. Tables are created automatically on first start.
3. Start the application:
   ```
   ./mvnw spring-boot:run
   ```
   On Windows use `mvnw.cmd spring-boot:run`, or run `PropertyflowApplication` from IntelliJ.
4. Open `http://localhost:8080` and sign in with the admin account. New agents register on the sign-up page and are activated by the admin under **Agents**.

### Optional settings
| Property | Default | Meaning |
|---|---|---|
| `app.commission.residential` | 2.0 | Initial residential commission (%). |
| `app.commission.commercial` | 2.5 | Initial commercial commission (%). |
| `app.commission.plot` | 1.5 | Initial plot commission (%). |
| `app.commission.agent-share` | 50.0 | Initial agent share of commission (%). |

After the first start the admin changes these from **Administration, Commission** and the values are stored in the database.

## Running the Tests
```
./mvnw test
```
Unit tests cover the services (deals and commission, visits, matching, lead stages and area conversion) with mocked repositories.

## REST API
| Method | Path | Description |
|---|---|---|
| GET | `/api/clients/{id}/matches` | Properties that match a client. |
| POST | `/api/visits` | Book a visit. |
| GET | `/api/properties/map` | Property locations for the map. |
| PATCH | `/api/deals/{id}/approve` | Approve a deal (admin only). |
| GET | `/api/notifications` | Latest notifications. |
| GET | `/api/notifications/unread-count` | Unread notification count. |
| POST | `/api/notifications/read` | Mark all notifications read. |
| GET | `/api/events/stream` | Live notification stream (server-sent events). |

## Project Structure
```
src/main/java/com/propertyflow/propertyflow
  config/        security and admin account setup
  controller/    MVC and REST controllers
  dto/           form and view objects
  exception/     business rule exceptions
  model/         entities and enums
  repository/    Spring Data repositories
  service/       business rules
src/main/resources
  templates/     Thymeleaf pages
  static/css/    styles
docs/            SRS, SDS, prototype, bug log and diagrams
```

## Git Workflow
Each feature is built on its own branch and merged into `main` through a pull request that is reviewed and merged by the other team member. History is never rewritten. Progress is recorded in `PROGRESS_LOG.md` and faults found during testing in `docs/BUG_LOG.md`.

## Future Work
A client-facing portal, payment tracking and document uploads are planned for a later version.