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