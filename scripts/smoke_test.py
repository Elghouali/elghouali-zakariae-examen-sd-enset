"""Integration smoke test against a running demo stack. Creates fictitious records."""
import json
import os
import time
import urllib.request
import urllib.error

BASE = os.getenv("BANKING_API_URL", "http://localhost:8088")
FRONTEND = os.getenv("BANKING_FRONTEND_URL", "http://localhost:4201")

def request(path, method="GET", body=None, expected=200):
    data = None if body is None else json.dumps(body).encode()
    req = urllib.request.Request(BASE + path, data=data, method=method,
                                 headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=15) as response:
        assert response.status == expected, (path, response.status)
        return json.load(response)

def wait_for(fn, label, timeout=120):
    deadline = time.monotonic() + timeout
    while True:
        try:
            value = fn()
            if value:
                return value
        except (OSError, ValueError, AssertionError) as exc:
            last = str(exc)
        else:
            last = "condition not ready"
        if time.monotonic() >= deadline:
            raise RuntimeError(f"{label}: {last}")
        time.sleep(3)

wait_for(lambda: request("/actuator/health")["status"] == "UP", "gateway")
wait_for(lambda: isinstance(request("/api/beneficiaries"), list), "beneficiary routing")
wait_for(lambda: isinstance(request("/api/transfers"), list), "transfer routing")
tools = wait_for(lambda: request("/api/chat/tools"), "MCP discovery")
assert len(tools) == 4, tools
for suffix in ("getAllBeneficiaries", "getBeneficiaryById", "getAllTransfers", "getTransferById"):
    assert any(name.endswith(suffix) for name in tools), tools

b = request("/api/beneficiaries", "POST", {
    "firstName": "Demo", "lastName": "CI", "rib": "123456789012345678901234",
    "type": "PHYSICAL"
}, 201)["id"]
wait_for(lambda: any(row["id"] == b and row["type"] == "PHYSICAL"
                     for row in request("/api/beneficiaries")), "beneficiary projection")
t = request("/api/transfers", "POST", {
    "beneficiaryId": b, "sourceRib": "987654321098765432109876",
    "amount": 1500, "description": "CI demo", "type": "NORMAL"
}, 201)["id"]
wait_for(lambda: request("/api/transfers/" + t)["status"] == "PENDING", "transfer projection")
request("/api/transfers/" + t + "/status", "PATCH", {"status": "EXECUTED"})
wait_for(lambda: request("/api/transfers/" + t)["status"] == "EXECUTED", "status projection")
with urllib.request.urlopen(FRONTEND + "/", timeout=15) as response:
    assert response.status == 200
with urllib.request.urlopen(FRONTEND + "/api/beneficiaries", timeout=15) as response:
    assert any(row["id"] == b for row in json.load(response))
print("PASS: gateway, CQRS projections, transfer transition, MCP discovery, frontend proxy")
