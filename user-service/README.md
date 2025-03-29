# User Service – Ice Hockey Manager

`user-service` je mikroservisa v rámci projektu **Ice Hockey Manager**, ktorá sa stará o správu používateľov – ich registráciu, prihlasovanie, úpravu údajov a získavanie informácií.

---

## Funkcionalita

| Endpoint             | Metóda | Popis                                              |
|----------------------|--------|-----------------------------------------------------|
| `/users/register`    | POST   | Registrácia nového používateľa                     |
| `/users/login`       | POST   | Prihlásenie používateľa (email + heslo)            |
| `/users/{userId}`    | GET    | Získanie používateľa podľa ID                      |
| `/users/{userId}`    | PUT    | Aktualizácia používateľa                           |

---

## Autor
- Samuel Tuka