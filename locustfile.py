import random
from locust import HttpUser, task, between

class BudgetUser(HttpUser):
    wait_time = between(1, 2)
    host = "http://localhost:8086"

    def on_start(self):
        self.team_id = random.choice([1, 2, 3, 4])
        self.budget_id = self.team_id
        self.transaction_id = None
