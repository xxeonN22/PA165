# Game Service – Ice Hockey Manager

The `game-service` is a microservice in the **Ice Hockey Manager** project responsible for scheduling, managing, simulating, and retrieving hockey matches. It supports game lifecycle operations, including generating league schedules and tracking team match history.

---

## Functionality

| Endpoint                               | Method | Description                                                   |
|----------------------------------------|--------|---------------------------------------------------------------|
| `/games/{gameId}`                      | GET    | Retrieve a game by its ID                                     |
| `/games`                               | GET    | Get all games (summaries)                                     |
| `/games/filter`                        | GET    | Get games filtered by league and season                       |
| `/games/schedule`                      | POST   | Schedule a new match                                          |
| `/games/{gameId}/result`              | PUT    | Update the result of a match                                  |
| `/games/{gameId}`                      | DELETE | Delete a game by ID                                           |
| `/games/history?teamId={teamId}`       | GET    | Retrieve match history of a team                              |
| `/games/generate-schedule`            | POST   | Generate an entire league schedule for a season               |
| `/games/{matchId}/simulate`           | POST   | Simulate a specific match                                     |
| `/games/upcoming`                      | POST   | Retrieve upcoming matches (for team or league based on input) |

---

## Author
- Radim Stejskal