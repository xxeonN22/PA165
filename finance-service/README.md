# Finance Service – Ice Hockey Manager

The `finance-service` is a microservice in the **Ice Hockey Manager** project responsible for managing financial operations related to hockey teams. This includes maintaining team budgets and recording transactions such as transfers, additions, and deductions of funds.

---

## Functionality

### 🔹 Budget Endpoints

| Endpoint                                | Method | Description                                                   |
|-----------------------------------------|--------|---------------------------------------------------------------|
| `/budgets`                              | POST   | Create a new team budget                                      |
| `/budgets/{budgetId}`                   | PUT    | Update an existing budget                                     |
| `/budgets/{budgetId}`                   | DELETE | Delete a budget by ID                                         |
| `/budgets/{budgetId}`                   | GET    | Retrieve budget by ID                                         |
| `/budgets/team/{teamId}`                | GET    | Retrieve budget by team ID                                    |
| `/budgets`                              | GET    | Get a list of all budgets                                     |
| `/budgets/{teamId}/deduct`              | POST   | Deduct an amount from the specified team's budget             |
| `/budgets/{teamId}/add`                 | POST   | Add an amount to the specified team's budget                  |
| `/budgets/transfer`                     | POST   | Transfer funds from one team to another                       |

---

### 🔹 Transaction Endpoints

| Endpoint                                  | Method | Description                                                   |
|-------------------------------------------|--------|---------------------------------------------------------------|
| `/transactions`                           | POST   | Create a new transaction record                               |
| `/transactions/{transactionId}`           | DELETE | Delete a transaction by ID                                    |
| `/transactions/{transactionId}`           | GET    | Retrieve a transaction by ID                                  |
| `/transactions`                           | GET    | Get a list of all transactions                                |

---

## Author
- Roland Olejník