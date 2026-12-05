# Spring Boot DevOps Demo

A production-oriented Spring Boot 3.5 application demonstrating containerization, Kubernetes deployment, health probes, graceful shutdown, structured logging, and CI/CD with GitHub Actions.

**Tech stack:** Java 17, Spring Boot 3.5.7, Maven, Docker, Kubernetes, and GitHub Actions.

## Features

- REST API for service status and personalized welcome messages
- Spring Boot Actuator health and Kubernetes liveness/readiness probes
- Graceful shutdown with in-flight request draining
- Request ID propagation through the `X-Request-Id` header
- Structured, sanitized request logging
- Docker multi-stage build
- Kubernetes Deployment and NodePort Service manifests
- GitHub Actions build and Docker Hub publishing workflow

## API Endpoints

Base URL when running locally:

```text
http://localhost:8080
```

| Method | Endpoint | Description | Success response |
|---|---|---|---|
| `GET` | `/` | Reports application status | `200 OK` with JSON |
| `GET` | `/welcome?name={name}` | Returns a personalized welcome | `200 OK` with plain text |
| `GET` | `/actuator/health` | Reports overall application health | `200 OK` with JSON |
| `GET` | `/actuator/health/liveness` | Kubernetes liveness state | `200 OK` with JSON |
| `GET` | `/actuator/health/readiness` | Kubernetes readiness state | `200 OK` with JSON |
| `GET` | `/actuator/info` | Exposes application information | `200 OK` with JSON |

### `GET /`

Returns the service status, message, and server timestamp.

```bash
curl -i http://localhost:8080/
```

Example response:

```json
{
  "status": "UP",
  "message": "Spring Boot DevOps demo application is running successfully",
  "timestamp": "2026-12-05T10:15:30Z"
}
```

### `GET /welcome?name={name}`

Accepts a required `name` query parameter. The name is trimmed and must contain between 1 and 100 characters.

```bash
curl -i "http://localhost:8080/welcome?name=Alice"
```

Example response:

```text
Welcome Alice
```

A missing, blank, or overlong name returns `400 Bad Request`:

```bash
curl -i "http://localhost:8080/welcome"
curl -i "http://localhost:8080/welcome?name=%20%20%20"
curl -i "http://localhost:8080/welcome?name=$(python3 -c 'print("A" * 101)')"
```

### Actuator endpoints

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/health/liveness
curl http://localhost:8080/actuator/health/readiness
curl http://localhost:8080/actuator/info
```

Example health response:

```json
{
  "status": "UP"
}
```

The Kubernetes probes expose health details with `show-details=never`. The application exposes the Actuator `health` and `info` endpoints only.

## Request ID Header

Every response includes an `X-Request-Id` header:

- If the incoming request provides a non-empty header of at most 64 characters, the application reuses it.
- Otherwise, it generates a UUID.
- The header is also available in MDC-backed application logs.

```bash
curl -i -H "X-Request-Id: demo-request-123" \
  "http://localhost:8080/welcome?name=Alice"
```

The response includes:

```text
X-Request-Id: demo-request-123
```

## Prerequisites

- Java 17
- Maven 3.9+
- Docker (for container builds)
- Kubernetes cluster with `kubectl` (for Kubernetes deployment)

## Run Locally

```bash
git clone https://github.com/tausifplanomasjid/spring-boot-devops-demo.git
cd spring-boot-devops-demo
mvn spring-boot:run
```

The application listens on port `8080` by default.

## Build and Test

```bash
mvn clean test
mvn clean package
java -jar target/spring-boot-devops-demo.jar
```

Override the application port:

```bash
SERVER_PORT=9090 mvn spring-boot:run
curl http://localhost:9090/
```

Set the application log level:

```bash
APP_LOG_LEVEL=DEBUG mvn spring-boot:run
```

## Run with Docker

```bash
docker build -t spring-boot-devops-demo:local .
docker run --rm -p 8080:8080 spring-boot-devops-demo:local
```

Test the container:

```bash
curl http://localhost:8080/
curl "http://localhost:8080/welcome?name=Alice"
curl http://localhost:8080/actuator/health/readiness
```

Override container environment variables:

```bash
docker run --rm -p 9090:8080 \
  -e SERVER_PORT=8080 \
  -e APP_LOG_LEVEL=DEBUG \
  spring-boot-devops-demo:local
```

## Deploy to Kubernetes

The included manifests deploy two replicas and expose the application through a NodePort service on port `30080`.

```bash
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl get pods,services
```

Access the application through the Kubernetes node IP:

```bash
curl http://<node-ip>:30080/
curl "http://<node-ip>:30080/welcome?name=Alice"
curl http://<node-ip>:30080/actuator/health/liveness
curl http://<node-ip>:30080/actuator/health/readiness
```

For a local cluster, NodePort access may be available at `localhost:30080`:

```bash
curl http://localhost:30080/
```

The Deployment configures:

- 2 replicas
- Container port `8080`
- Startup, liveness, and readiness probes
- 30-second termination grace period
- 5-second pre-stop delay
- `INFO` application logging by default

## GitHub Actions CI/CD

The workflow at `.github/workflows/ci.yml` runs on pushes to `main` and supports manual execution.

It performs:

1. Java 17 setup
2. Maven build and tests
3. Docker Hub authentication
4. Docker Buildx setup
5. Image build and push

Configure these repository secrets:

| Secret | Purpose |
|---|---|
| `DOCKERHUB_USERNAME` | Docker Hub username and image owner |
| `DOCKERHUB_TOKEN` | Docker Hub access token |

The workflow publishes:

```text
docker.io/<DOCKERHUB_USERNAME>/spring-boot-devops-demo:latest
docker.io/<DOCKERHUB_USERNAME>/spring-boot-devops-demo:<github-sha>
```

## Configuration

| Property / environment variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP server port |
| `APP_LOG_LEVEL` | `INFO` | Log level for `com.example.demo` |
| `spring.application.name` | `spring-boot-devops-demo` | Application name |
| `management.endpoints.web.exposure.include` | `health,info` | Exposed Actuator endpoints |

Structured console logging can be enabled with the ECS or Logstash format:

```bash
LOGGING_STRUCTURED_FORMAT_CONSOLE=ecs mvn spring-boot:run
```

## Project Structure

```text
.
├── .github/workflows/ci.yml       # Build and Docker image publishing
├── k8s/
│   ├── deployment.yaml            # 2-replicas Kubernetes Deployment
│   └── service.yaml               # NodePort service on port 30080
├── src/main/java/com/example/demo/
│   ├── DemoApplication.java       # Spring Boot entry point and lifecycle logs
│   └── web/
│       ├── DemoController.java    # REST endpoints
│       ├── RequestLoggingFilter.java
│       └── LogSanitizer.java
├── src/main/resources/
│   └── application.properties     # Server, actuator, and logging configuration
├── src/test/java/                 # Integration tests
├── Dockerfile                     # Multi-stage Java 17 image build
└── pom.xml                        # Maven dependencies and build configuration
```

## License

Add a license to this repository if one is required for redistribution or public use.
