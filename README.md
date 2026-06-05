# Spring Cloud Stream Kafka App

Basic Spring Cloud Stream application that reads from `input-topic`, processes each string message, and writes to `output-topic`.

## Run

Start Kafka and Kafka UI:

```bash
docker compose up -d
```

Run the app:

```bash
mvn spring-boot:run
```

Kafka UI is available at:

```text
http://localhost:8080
```

## Test The Stream

Open Kafka UI, create or select `input-topic`, and produce a message such as:

```text
hello
```

Then check `output-topic`. The app should produce:

```text
Processed message: hello
```

## Verify Locally

```bash
mvn test
```
