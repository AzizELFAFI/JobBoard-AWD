const root = (process.env.EUREKA_URL || 'http://127.0.0.1:8761/eureka/').replace(/\/$/, '');
const host = process.env.SERVICE_HOST || '127.0.0.1';
const app = 'MEETING';

function register(port) {
  const id = `${host}:${app}:${port}`;
  const base = `http://${host}:${port}`;
  const instance = {
    instanceId: id, app, vipAddress: app.toLowerCase(), hostName: host, ipAddr: host, status: 'UP',
    port: { $: port, '@enabled': 'true' },
    dataCenterInfo: { '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo', name: 'MyOwn' },
    homePageUrl: base, healthCheckUrl: base + '/health', statusPageUrl: base + '/info',
  };
  const url = `${root}/apps/${app}/${encodeURIComponent(id)}`;
  async function heartbeat() {
    try {
      const response = await fetch(url, { method: 'PUT', signal: AbortSignal.timeout(3000) });
      if (response.ok) return;
      if (response.status !== 404) throw new Error(`heartbeat HTTP ${response.status}`);
      const registration = await fetch(`${root}/apps/${app}`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ instance }), signal: AbortSignal.timeout(3000),
      });
      if (!registration.ok) throw new Error(`registration HTTP ${registration.status}`);
    } catch (error) {
      console.warn('Eureka:', error.message);
    }
  }
  void heartbeat();
  const timer = setInterval(heartbeat, 20000);
  return async () => {
    clearInterval(timer);
    await fetch(url, { method: 'DELETE', signal: AbortSignal.timeout(3000) }).catch(() => {});
  };
}

module.exports = register;
