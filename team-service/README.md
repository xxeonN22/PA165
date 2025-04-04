# Team Service – Ice Hockey Manager

The `team-service` is a microservice in the **Ice Hockey Manager** project responsible for managing hockey teams, leagues, managers, and players. It handles operations such as team creation, player assignment, league management, and detailed team information retrieval.

---

## Functionality

| Endpoint                                 | Method | Description                                             |
|------------------------------------------|--------|---------------------------------------------------------|
| `/teams`                                 | POST   | Create a new team                                       |
| `/teams/{teamId}`                        | PUT    | Update existing team                                    |
| `/teams/{teamId}`                        | DELETE | Delete team by ID                                       |
| `/teams/{teamId}`                        | GET    | Get team details by ID                                  |
| `/teams`                                 | GET    | Get all teams                                           |
| `/teams/available`                       | GET    | Get all available (unassigned) teams                    |
| `/teams/league/{leagueId}`              | GET    | Get all teams in a specific league                      |
| `/teams/{teamId}/players/ids`           | GET    | Get IDs of all players in the team                      |
| `/teams/{teamId}/players/stats`         | GET    | Get full player roster with stats                       |
| `/teams/{teamId}/players/{playerId}`    | POST   | Assign player to team                                   |
| `/teams/{teamId}/players/{playerId}`    | DELETE | Remove player from team                                 |
| `/teams/transfer`                        | POST   | Transfer player from one team to another                |
| `/teams/{teamId}/manager/{managerId}`   | POST   | Assign manager to team                                  |
| `/teams/{teamId}/manager`               | DELETE | Remove manager from team                                |
| `/teams/leagues`                         | POST   | Create a new league                                     |
| `/teams/leagues/{leagueId}`             | PUT    | Update league                                           |
| `/teams/leagues/{leagueId}`             | DELETE | Delete league                                           |
| `/teams/leagues`                         | GET    | Get all leagues                                         |
| `/teams/leagues/{leagueId}`             | GET    | Get league details by ID                                |
| `/teams/{teamId}/league/{leagueId}`     | POST   | Assign team to league                                   |
| `/teams/{teamId}/league`                | DELETE | Remove team from league                                 |

---

## Author
- Samuel Tuka