import asyncio
import logging
import os
from contextlib import asynccontextmanager
from urllib.parse import quote
import httpx


@asynccontextmanager
async def lifespan(app):
    if os.getenv("EUREKA_ENABLED", "true") == "false":
        yield
        return

    root = os.getenv("EUREKA_URL", "http://127.0.0.1:8761/eureka/").rstrip("/")
    host = os.getenv("SERVICE_HOST", "127.0.0.1")
    port = int(os.getenv("PORT", "8084"))
    service = "NOTIFICATION"
    instance_id = f"{host}:{service}:{port}"
    collection = f"{root}/apps/{service}"
    instance_url = f"{collection}/{quote(instance_id, safe='')}"
    base = f"http://{host}:{port}"
    entry = {"instance": {
        "instanceId": instance_id, "app": service, "vipAddress": service.lower(), "hostName": host,
        "ipAddr": host, "status": "UP", "port": {"$": port, "@enabled": "true"},
        "dataCenterInfo": {"@class": "com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo", "name": "MyOwn"},
        "homePageUrl": base, "healthCheckUrl": base + "/health", "statusPageUrl": base + "/info",
    }}

    async with httpx.AsyncClient(timeout=3) as client:
        async def heartbeat():
            while True:
                try:
                    response = await client.put(instance_url)
                    if response.status_code == 404:
                        response = await client.post(collection, json=entry)
                    response.raise_for_status()
                except httpx.HTTPError as error:
                    logging.getLogger(__name__).warning("Eureka: %s", error)
                await asyncio.sleep(20)

        task = asyncio.create_task(heartbeat())
        try:
            yield
        finally:
            task.cancel()
            await asyncio.gather(task, return_exceptions=True)
            try:
                await client.delete(instance_url)
            except httpx.HTTPError:
                pass
