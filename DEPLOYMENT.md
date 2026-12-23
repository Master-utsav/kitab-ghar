# Kitab Ghar — Docker Hub → GitHub Actions → AWS EC2 (PM2) Deployment

Every service has its own `Dockerfile` and its own path-filtered GitHub Actions workflow under `.github/workflows/`.
When you push changes to a single service (for example `backend-services/user-service/**`), **only that service's workflow runs**, builds & pushes its Docker image to **Docker Hub**, SSHes into your EC2 server, pulls the new image, and restarts the container under **PM2**.

## Architecture & Ports

| Service | Port | Docker Hub Image | Workflow |
| --- | --- | --- | --- |
| `eureka-server` | `8761` | `<DOCKERHUB_USERNAME>/kitab-ghar-eureka-server:latest` | `.github/workflows/eureka-server.yml` |
| `api-gateway` | `8080` | `<DOCKERHUB_USERNAME>/kitab-ghar-api-gateway:latest` | `.github/workflows/api-gateway.yml` |
| `user-service` | `8081` | `<DOCKERHUB_USERNAME>/kitab-ghar-user-service:latest` | `.github/workflows/user-service.yml` |
| `mail-service` | `8082` | `<DOCKERHUB_USERNAME>/kitab-ghar-mail-service:latest` | `.github/workflows/mail-service.yml` |
| `book-service` | `8083` | `<DOCKERHUB_USERNAME>/kitab-ghar-book-service:latest` | `.github/workflows/book-service.yml` |
| `payment-service` | `8084` | `<DOCKERHUB_USERNAME>/kitab-ghar-payment-service:latest` | `.github/workflows/payment-service.yml` |
| `frontend-service` | `3000` | `<DOCKERHUB_USERNAME>/kitab-ghar-frontend-service:latest` | `.github/workflows/frontend-service.yml` |

---

## Step 1: Add GitHub Repository Secrets

See [GITHUB_SECRETS.md](./GITHUB_SECRETS.md) for the complete list of required secrets (`DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `SERVER_HOST`, `SERVER_USER`, `SERVER_SSH_KEY`, `NEXT_PUBLIC_API_BASE_URL`) and optional per-service host secrets (`EUREKA_SERVER_HOST`, `API_GATEWAY_HOST`, `USER_SERVICE_HOST`, `MAIL_SERVICE_HOST`, `BOOK_SERVICE_HOST`, `PAYMENT_SERVICE_HOST`, `FRONTEND_SERVICE_HOST`).

## Step 2: Set Up the MySQL Databases

Run [schema.sql](./schema.sql) against your MySQL / AWS RDS instance:

```bash
mysql -h <db-host> -u <db-user> -p < schema.sql
```

This creates all 4 databases (`kitab_ghar_user`, `kitab_ghar_mail`, `kitab_ghar_book`, `kitab_ghar_payment`) with all tables, foreign keys, indexes, and constraints.

## Step 3: Prepare Each EC2 Instance

On every EC2 server, install **Docker** and **PM2**, then log in to Docker Hub once if your repos are private:

```bash
echo "<DOCKERHUB_TOKEN>" | docker login -u <DOCKERHUB_USERNAME> --password-stdin
```

Create the mounted `application.properties` file for each backend service running on that EC2 instance:

```text
$HOME/secrets/kitab-ghar/eureka-server/application.properties
$HOME/secrets/kitab-ghar/api-gateway/application.properties
$HOME/secrets/kitab-ghar/user-service/application.properties
$HOME/secrets/kitab-ghar/mail-service/application.properties
$HOME/secrets/kitab-ghar/book-service/application.properties
$HOME/secrets/kitab-ghar/payment-service/application.properties
```

### Multi-Machine Tips

- **`EUREKA_URL`**: set to `http://<eureka-ip>:8761/eureka/` on every client service.
- **`INSTANCE_HOSTNAME`**: set to that EC2 instance's reachable IP (prefer private VPC IP when all instances share a VPC, or public IP otherwise).
- **`MAIL_SERVICE_URL`**: in `user-service` and `book-service`, set to `http://<api-gateway-ip>:8080` so inter-service mail calls route through the gateway (`lb://mail-service`).
- **`JWT_SECRET`**: must be identical across `user-service`, `book-service`, and `payment-service`.
- **`CORS_ALLOWED_ORIGINS`**: include your frontend URL (e.g. `http://<frontend-ip>:3000`) on `api-gateway` and `user-service`.
- **`NEXT_PUBLIC_API_BASE_URL`**: set this GitHub secret to `http://<api-gateway-public-ip>:8080` (baked into the Next.js image at build time).

## Step 4: AWS Security Group Ports

| Service | Port | Who needs access |
| --- | --- | --- |
| `eureka-server` | `8761` | All backend EC2 instances |
| `api-gateway` | `8080` | Public / Frontend / Backend inter-service calls |
| `user-service` | `8081` | `api-gateway` (VPC) |
| `mail-service` | `8082` | `api-gateway` (VPC) |
| `book-service` | `8083` | `api-gateway` (VPC) |
| `payment-service` | `8084` | `api-gateway` (VPC) |
| `frontend-service` | `3000` | Public / Reverse Proxy (Nginx/ALB) |

## Step 5: Deploy Order

Trigger workflows via **push to `main`** (path-filtered) or **Actions → Run workflow** in this order on first deployment:

1. `eureka-server`
2. `api-gateway`
3. `mail-service`
4. `user-service`
5. `book-service`
6. `payment-service`
7. `frontend-service`

## Useful PM2 & Docker Commands on EC2

```bash
pm2 status                    # Check running services
pm2 logs user-service         # View live container logs
pm2 restart api-gateway       # Restart a service
docker ps                     # Verify container port bindings
```
