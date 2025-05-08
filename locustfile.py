import random
from locust import HttpUser, task, between

class BudgetUser(HttpUser):
    wait_time = between(1, 2)
    host = "http://localhost:8086"

    def on_start(self):
        self.team_id = random.choice([1, 2, 3, 4])
        self.budget_id = self.team_id
        self.transaction_id = None

 @task
    def view_all_budgets(self):
        self.client.get("/budgets")

    @task
    def view_budget_by_id(self):
        if self.budget_id:
            self.client.get(f"/budgets/{self.budget_id}")

    @task
    def view_budget_by_team_id(self):
        self.client.get(f"/budgets/team/{self.team_id}")

    @task
    def update_budget(self):
        if self.budget_id:
            self.client.put(f"/budgets/{self.budget_id}", json={
                "amount": random.randint(5000, 15000)
            })

    @task
    def deduct_budget(self):
        self.client.post(f"/budgets/{self.team_id}/deduct", json={
            "amount": random.randint(100, 500)
        })

    @task
    def add_budget(self):
        self.client.post(f"/budgets/{self.team_id}/add", json={
            "amount": random.randint(500, 1000)
        })

        @task
        def transfer_funds(self):
            to_team = random.choice([t for t in [1, 2, 3, 4] if t != self.team_id])
            self.client.post("/budgets/transfer", json={
                "fromTeamId": self.team_id,
                "toTeamId": to_team,
                "amount": random.randint(100, 500),
                "transactionType": "TEAM_TRANSFER"
            })

        @task
        def view_transactions(self):
            self.client.get("/transactions")

        @task
        def view_transaction_by_id(self):
            if self.transaction_id:
                self.client.get(f"/transactions/{self.transaction_id}")

        @task
        def create_transaction(self):
            response = self.client.post("/transactions", json={
                "fromTeamId": self.team_id,
                "toTeamId": self.team_id + 1,
                "amount": random.randint(100, 300),
                "transferType": "TEAM_TRANSFER"
            })
            if response.status_code == 200:
                self.transaction_id = response.json()["data"]["transactionId"]

        @task
        def delete_transaction(self):
            if self.transaction_id:
                self.client.delete(f"/transactions/{self.transaction_id}")
                self.transaction_id = None