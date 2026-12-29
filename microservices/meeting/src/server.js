const app = require('./app');

const register = require('./discovery');

const PORT = Number(process.env.PORT || 8083);

const server = app.listen(PORT, () => {
  if (process.env.EUREKA_ENABLED !== 'false') {
    const deregister = register(PORT);
    const shutdown = async () => {
      await deregister();
      server.close();
    };
    process.once('SIGTERM', shutdown);
    process.once('SIGINT', shutdown);
  }
  console.log(`meeting microservice running on http://localhost:${PORT}`);
  console.log(`Swagger UI: http://localhost:${PORT}/swagger-ui`);
});
