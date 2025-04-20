# User Service – Ice Hockey Manager

The `user-service` is a microservice in the **Ice Hockey Manager** project responsible for managing users. It handles user registration, login, data updates, and retrieval of user information.

---

## Functionality

| Endpoint              | Method | Description                                         |
|-----------------------|--------|-----------------------------------------------------|
| `/users/register`     | POST   | Registers a new user with the provided information. |
| `/users/login`        | POST   | Authenticates a user using email and password.      |
| `/users/{userId}`     | GET    | Retrieves user details by their unique ID.          |
| `/users/{userId}`     | PUT    | Updates an existing user's data.                    |
| `/users/{userId}`     | DELETE | Delete an existing user.                            |

---

## Author
- Samuel Tuka