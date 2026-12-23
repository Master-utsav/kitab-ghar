# GitHub Repository Secrets Checklist

Add these under **GitHub Repo → Settings → Secrets and variables → Actions → New repository secret**.

## 1. Required Secrets (All Workflows)

| Secret Name | Example / What to Put | Used By |
| --- | --- | --- |
| `DOCKERHUB_USERNAME` | Your Docker Hub username (e.g. `utsavpatel`) | All 7 workflows |
| `DOCKERHUB_TOKEN` | Docker Hub Personal Access Token (Read & Write scope) | All 7 workflows |
| `SERVER_HOST` | Default EC2 public IP or domain (fallback if per-service host is not set) | All 7 workflows |
| `SERVER_USER` | SSH username (e.g. `ubuntu` or `ec2-user`) | All 7 workflows |
| `SERVER_SSH_KEY` | Full contents of your EC2 `.pem` private key (`-----BEGIN ... END-----`) | All 7 workflows |

## 2. Frontend Build Secret

| Secret Name | Example / What to Put | Used By |
| --- | --- | --- |
| `NEXT_PUBLIC_API_BASE_URL` | `http://<api-gateway-public-ip>:8080` (or `https://api.yourdomain.com`) | `frontend-service.yml` |

## 3. Optional Per-Service EC2 Host Secrets (Multi-Machine Setup)

Only needed if your services run on **different EC2 instances**. If a secret below is not set, its workflow automatically falls back to `SERVER_HOST`.

| Secret Name | Example / What to Put | Used By |
| --- | --- | --- |
| `EUREKA_SERVER_HOST` | EC2 IP/domain for `eureka-server` (`8761`) | `eureka-server.yml` |
| `API_GATEWAY_HOST` | EC2 IP/domain for `api-gateway` (`8080`) | `api-gateway.yml` |
| `USER_SERVICE_HOST` | EC2 IP/domain for `user-service` (`8081`) | `user-service.yml` |
| `MAIL_SERVICE_HOST` | EC2 IP/domain for `mail-service` (`8082`) | `mail-service.yml` |
| `BOOK_SERVICE_HOST` | EC2 IP/domain for `book-service` (`8083`) | `book-service.yml` |
| `PAYMENT_SERVICE_HOST` | EC2 IP/domain for `payment-service` (`8084`) | `payment-service.yml` |
| `FRONTEND_SERVICE_HOST` | EC2 IP/domain for `frontend-service` (`3000`) | `frontend-service.yml` |

## 4. EC2 Server Config Files (Not Stored in GitHub)

Each backend workflow mounts `application.properties` directly from your EC2 server:

```text
$HOME/secrets/kitab-ghar/eureka-server/application.properties
$HOME/secrets/kitab-ghar/api-gateway/application.properties
$HOME/secrets/kitab-ghar/user-service/application.properties
$HOME/secrets/kitab-ghar/mail-service/application.properties
$HOME/secrets/kitab-ghar/book-service/application.properties
$HOME/secrets/kitab-ghar/payment-service/application.properties
```

On each EC2 server, make sure:
- **Docker** and **PM2** are installed.
- `EUREKA_URL` points to `http://<eureka-ip>:8761/eureka/`.
- `INSTANCE_HOSTNAME` is set to that EC2 instance's reachable IP (private IP inside the same VPC, or public IP).
- `MAIL_SERVICE_URL` in `user-service` and `book-service` points to `http://<api-gateway-ip>:8080`.
- `JWT_SECRET` is identical across `user-service`, `book-service`, and `payment-service`.
