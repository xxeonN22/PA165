import random

from locust import HttpUser, SequentialTaskSet, task, between

class UserFlow(SequentialTaskSet):
    def on_start(self):
        self.auth_headers = {"Authorization": "Bearer YOUR_REAL_TOKEN_HERE"} #You need to add your token here
        self.league_id = None
        self.team_one_id = None
        self.team_two_id = None
        self.budget_id_one = None
        self.budget_id_two = None

    @task
    def create_league(self):
        response = self.client.post(
            "http://localhost:8081/teams/leagues",
            headers=self.auth_headers,
            json={
                "name": "League " + str(random.randint(1, 100000)),
                "country": "Slovensko"
            }
        )
        self.league_id = response.json()["data"]["id"]

    @task
    def create_team_one(self):
        response = self.client.post("http://localhost:8081/teams", headers=self.auth_headers, json={
            "name": "Team "  + str(random.randint(1, 100000)),
            "initialBudgetAmount": 5000000,
            "leagueId": self.league_id
        })
        self.team_one_id = response.json()["data"]["id"]

    @task
    def create_team_two(self):
        response = self.client.post("http://localhost:8081/teams", headers=self.auth_headers, json={
            "name": "Team "  + str(random.randint(1, 100000)),
            "initialBudgetAmount": 5000000,
            "leagueId": self.league_id
        })
        self.team_two_id = response.json()["data"]["id"]

    @task
    def get_budget_one(self):
        response = self.client.get(f"http://localhost:8086/budgets/team/{self.team_one_id}")
        self.budget_id_one = response.json()["data"]["budgetId"]

    @task
    def get_budget_two(self):
        response = self.client.get(f"http://localhost:8086/budgets/team/{self.team_two_id}")
        self.budget_id_two = response.json()["data"]["budgetId"]

    @task
    def update_budget(self):
        if self.budget_id_two:
            self.client.put(f"http://localhost:8086/budgets/{self.budget_id_two}", headers=self.auth_headers, json={
                "amount": 6000000
            })

    @task
    def transfer_funds(self):
        if self.team_one_id and self.team_two_id:
            self.client.post("http://localhost:8086/budgets/transfer", headers=self.auth_headers, json={
                "fromTeamId": self.team_one_id,
                "toTeamId": self.team_two_id,
                "amount": 10000,
                "transactionType": "TEAM_TRANSFER"
            })

    @task
    def create_player_one(self):
        self.client.post("http://localhost:8082/players", headers=self.auth_headers, json={
            "firstName": "Juraj",
            "lastName": "Slafkovský",
            "marketValue": 5,
            "position": "FORWARD",
            "strength": 99,
            "teamId": self.team_one_id
        })

    @task
    def create_player_two(self):
        self.client.post("http://localhost:8082/players", headers=self.auth_headers, json={
            "firstName": "Slafko",
            "lastName": "Jurovský",
            "marketValue": 2,
            "position": "FORWARD",
            "strength": 1,
            "teamId": self.team_two_id
        })


class AppScenarioUser(HttpUser):
    host = ""
    wait_time = between(1, 2)
    tasks = [UserFlow]
