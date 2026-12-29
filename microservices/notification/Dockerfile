FROM python:3.13-slim
WORKDIR /app
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
COPY microservices/notification/requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY microservices/notification/app ./app
USER 10001:10001
EXPOSE 8084
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8084"]
