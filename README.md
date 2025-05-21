# ICE HOCKEY MANAGER   [![pipeline status](https://gitlab.fi.muni.cz/xtuka/pa165-semester-project/badges/main/pipeline.svg)](https://gitlab.fi.muni.cz/xtuka/pa165-semester-project/-/commits/main)


### Project Overview
Ice Hockey Manager is a Java Enterprise project developed using **Spring Boot**. The application allows players to manage hockey teams across multiple European leagues, draft players, trade free agents, and track match results generated randomly.

This project was developed as a semester assignment during the **PA165** course at the **Faculty of Informatics, Masaryk University (MUNI)**, in the spring of 2025.

---

### Assignment

<details>
  <summary>Click to see the assignment</summary>

Several human players (at least two) can manage their hockey teams out of a list of real ice hockey teams from various European championships. Human players can pick their team and add/remove ice hockey players from a list of available free agents. There is a schedule of games, and results are generated based on player characteristics (no need for an advanced algorithm – simple randomization is sufficient!).

An admin can add new hockey players to the list of free agents and update their attributes before they are selected by human players. Optionally, a budget system can be implemented for each team to enable buying and selling players based on financial constraints.

</details>

---

### Microservices

#### 👤 User Service
Handles **user management**, including:
- User registration and login
- Retrieving and updating user profiles

#### 🏒 Team Service
Responsible for managing **hockey teams** across different leagues. This service allows players to:
- Create and update teams
- Assign or transfer managers and players
- Manage leagues and team rosters
- Handle transfers between teams

#### 👥 Player Service
Manages all **hockey player data**, including:
- Creating, updating, retrieving, and deleting players
- Filtering players by team or listing available free agents
- Managing player attributes like position, strength, and market value

#### 🎮 Game Service
Handles **match scheduling and simulation**, including:
- Scheduling and generating games by season or league
- Simulating match outcomes
- Tracking upcoming games and team history
- Returning game summaries and results

#### 💰 Finance Service
Manages **team finances**, including:
- Creating and updating team budgets
- Adding and deducting funds
- Transferring money between teams
- Recording and retrieving financial transactions

---

### Use Case Diagram
![UseCaseDiagram.png](docs/use-case%20diagram/UseCaseDiagram.png)

---

### DTO Class Diagram
![GeneralDto.png](docs/dto%20diagrams/GeneralDto.png)

---

### Setup & Installation

To run the Ice Hockey Manager project locally, follow these steps.

---

#### ✅ Prerequisites

Ensure you have the following installed:

- **Java 21**
- **Docker + Docker Compose**
- **Git**

---

#### 📦 Clone the Repository

```bash
  git clone git@gitlab.fi.muni.cz:xtuka/pa165-semester-project.git
  cd pa165-semester-project
```

#### ⚙️ Check if all the ports are available

```bash
  for port in {8081..8086}; do
  lsof -i :$port | grep LISTEN && echo "Port $port is in use" || echo "Port $port is free"
done
```

#### ⚙️ Kill the process on given port

```bash
  lsof -i :<port>
  kill -9 <PID>
```  
Use **sudo** if needed.

Replace **port** with the actual port number and **PID** with the process ID from the lsof output.

#### ⚙️ Build the project

```bash
  mvn clean install
```

#### 🐳 Run all the services via docker compose

```bash
  docker compose build --no-cache
  docker compose up
```

### 📚 API Documentation

Each microservice exposes its own Swagger UI for exploring the REST API:

- **Team Service** → [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)
- **Player Service** → [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html)
- **Game Service** → [http://localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html)
- **User Service** → [http://localhost:8084/swagger-ui/index.html](http://localhost:8084/swagger-ui/index.html)
- **Finance Service** → [http://localhost:8086/swagger-ui/index.html](http://localhost:8086/swagger-ui/index.html)

---

### 🔄 ActiveMQ Artemis communication
- The async communication is implemented between the **Team Service** and the **Finance Service** using **ActiveMQ Artemis**.
- The **Finance Service** listens to the team-budget-queue queue for messages from the **Team Service** signaling a creation of a new team.
- The **Team Service** sends an ACK message to the queue with the team ID and budget

---

### 📈 Observability (Prometheus + Loki + Grafana)

####  Prerequisites

- **Repository was cloned successfully**
- **All - services, prometheus, grafana, promtail, loki, exporters, artemis, databases - are up and running**

#### 🧾 Instructions for running Grafana and displaying dashboards for monitoring metrics
1. Navigate to the URL `http://localhost:3000/login` and login using `admin` username and `admin` password.
2. You don't need to update the password, just simply press `Skip` at the bottom left.
3. You will be redirected to the `Home` screen.
4. Click on the `Dashboards` on the left side panel. You will be redirected to `http://localhost:3000/dashboards`.
5. Click on one of the dashboards in the list - `Postgres` or `Spring Boot`.
6. It will navigate you to the next screen. Click on `Spring Boot Observability` or `PostgresSQL Database`.
7. Do some requests from using Swagger open API and the data will show up.
8. If you don's see data, make sure there is `Last 5 minutes` and `10s` refresh rate selected.
9. At `SQL dashboard` you can select database from the list. There is `instance` filter at the top.

![img.png](docs/grafana/spring-dashboard.png)

![img_1.png](docs/grafana/postgres-dashboard.png)

---

### 🌱 Database seeding and optional clearing

- Database seeding and optional clear is meant to be used in dev mode. 
- Seeders work only in `dev` mode thanks to this annotation `@Profile("dev")` above `DatabaseSeeder` class that is present in each service under `util` folder.
- Ensure there is `.env` file in the root of the project.
- Put `SPRING_PROFILES_ACTIVE=dev` in the `.env`
- `docker compose down -v` to remove existing containers, networks and volumes
- `docker compose up` to run services again, now you should be able to see seeding in the logs of services
- In case you don't want seeding, just change `SPRING_PROFILES_ACTIVE` to `prod` in the `.env`
---

### Security

#### 1. Authentication
Add the header `Authorization` with the value `Bearer <token>` to each request. Use the access token provided by the seminar client.
Or you can use the `Authorize` button in each service's swagger UI. Navigate to `http://localhost:8084/swagger-ui/index.html#/`.
Open developer console using `F12` key. Go to the `Network` tab.  Click on the `Authorize` button at the top right. In the modal window, make sure all the scopes are selected
and click again `Authorize` button for the `MUNI`. You will be redirected where you should click on `Yes continue`.
In case you dont want to do this for each microservice - There will be token request in `Network` tab. Click on it. 
There is access token attribute in response or preview. Copy this token and paste it to the Bearer for other services.

---

#### 2. Scopes & Permissions

| Scope           | Role      | Allowed methods                |
|-----------------|-----------|--------------------------------|
| `SCOPE_test_1`  | User      | `GET`, `POST`, `PUT`           |
| `SCOPE_test_2`  | **Admin** | `GET`, `POST`, `PUT`, `DELETE` |

`SCOPE_test_2` grants administrator privileges. You need it to:

- Create a new team manager
- Access any `DELETE` endpoint

---

#### 3. Team Ownership Check

For the following endpoints:

- `PUT /teams/{teamId}`
- `POST /teams/{teamId}/players/{playerId}`

The request is allowed **only if** one of these conditions is met:

1. The e-mail address in your token matches the manager’s e-mail of the target team.
2. Your token contains the admin scope `SCOPE_test_2`.

If neither condition is satisfied, the server responds with **403 Forbidden**.

### ▶️ Runnable scenario

This project includes a [Locust](https://locust.io/) script to simulate user interactions across services.

### Prerequisites

- Python 3.10+ installed
- All microservices running locally (via Docker Compose)
- A valid **Bearer token** with appropriate scopes:
    - `SCOPE_test_1` for standard endpoints (e.g. POST, PUT)

### Setup

1. **Install Locust**  
   Run the following command:
   ```
   pip install locust
   ```

2. **Set your token**  
   Open `locustfile.py` and update the following line:
   ```
   self.auth_headers = {"Authorization": "Bearer YOUR_REAL_TOKEN_HERE"}
   ```

3. **Ensure services are running**  
   The following services must be accessible:
    - `localhost:8081` → Team service
    - `localhost:8086` → Finance service
    - `localhost:8082` → Player service

### Running Locust

To start the scenario, run:
```
locust
```

Then open your browser and navigate to [http://localhost:8089](http://localhost:8089) to configure and launch the scenario.

In the scenario configuration you can choose the maximum amount of users and user increment per second.

### The scenario does the following tasks sequentially for each user:
- Create a league
- Create two team
- Return budgets of both teams
- Update one of the returned budgets
- Transfer some funds between created teams
- Create a player for each of the created teams

---

### ☁️ Openshift APIs
- TODO - Will be added in case we implement this optional task.
---

### Contributors
| First Name | Last Name | GitLab Link                                    |
|------------|-----------|------------------------------------------------|
| **Samuel**     | **Tuka**      | [xtuka](https://gitlab.fi.muni.cz/xtuka)       |
| Roland     | Olejník   | [xolejnik](https://gitlab.fi.muni.cz/xolejnik) |
| Radim      | Stejskal  | [xstejsk](https://gitlab.fi.muni.cz/xstejsk)   |

---

### License
This project is licensed under the **MIT License**.