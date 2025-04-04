# Player Service – Ice Hockey Manager

The `player-service` is a microservice in the **Ice Hockey Manager** project responsible for managing hockey players. It allows creating, updating, deleting, and retrieving player information, including filtering by team and retrieving free agents.

---

## Functionality

| Endpoint                          | Method | Description                                              |
|-----------------------------------|--------|----------------------------------------------------------|
| `/players`                        | POST   | Create a new player                                      |
| `/players/{playerId}`            | PUT    | Update an existing player                                |
| `/players/{playerId}`            | DELETE | Delete a player by ID                                    |
| `/players/{playerId}`            | GET    | Retrieve player details by ID                            |
| `/players`                        | GET    | Get a list of all players                                |
| `/players/team/{teamId}`         | GET    | Get all players assigned to a specific team              |
| `/players/free-agents`           | GET    | Get all free agent players (not assigned to any team)    |

---

## Author
- Samuel Tuka