import concurrent.futures
import json
import os
from urllib.error import HTTPError
from urllib.request import Request, urlopen

ports = [int(part) for part in os.getenv("BOOK_PORTS", "18070,18071,18072").split(",")]

def call(port, route, payload=None, method="GET"):
    req = Request(f"http://127.0.0.1:{port}{route}",
                  data=None if payload is None else json.dumps(payload).encode(),
                  headers={"Content-Type": "application/json"}, method=method)
    try:
        with urlopen(req, timeout=15) as response:
            return response.status, json.load(response)
    except HTTPError as error:
        return error.code, json.load(error)

def main():
    status, book = call(ports[0], "/api/books", {"title": "Concurrence JPA", "stock": 5}, "POST")
    assert status == 201, (status, book)
    item = f"/api/books/{book['id']}"
    with concurrent.futures.ThreadPoolExecutor(max_workers=25) as pool:
        result = list(pool.map(lambda index: call(ports[index % len(ports)], item + "/borrow", method="POST"), range(50)))
    success = [body for status, body in result if status == 200]
    conflicts = sum(status == 409 for status, _ in result)
    print(f"Emprunts validés : {len(success)}, refusés : {conflicts}")
    assert len(success) == 5 and conflicts == 45, result
    assert all(body["stock"] >= 0 for body in success)
    for port in ports:
        status, body = call(port, item)
        assert status == 200 and body["book"]["stock"] == 0, body
    print(f"Livre #{book['id']} : stock de 0 sur toutes les instances.")

if __name__ == "__main__":
    main()
