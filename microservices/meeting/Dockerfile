FROM node:22-alpine
WORKDIR /app
COPY microservices/meeting/package*.json ./
RUN npm ci --omit=dev --no-audit --no-fund
COPY microservices/meeting/src ./src
USER node
EXPOSE 8083
CMD ["node", "src/server.js"]
