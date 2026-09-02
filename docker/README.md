# Jenkins Multi-Environment Docker Setup

Complete Docker setup for deploying Jenkins across 3 environments: **Development**, **Staging**, and **Production**.

## 📁 Directory Structure

```
docker/
├── jenkins/
│   ├── Dockerfile
│   ├── plugins.txt
│   └── casc.yaml
├── postgres/
│   └── init-scripts/
├── scripts/
├── docker-compose.dev.yml
├── docker-compose.stg.yml
├── docker-compose.prd.yml
└── .env.example
```

## 🚀 Quick Start

### 1. Prepare Environment Variables

```bash
cd docker
cp .env.example .env
# Edit .env with your actual credentials
```

### 2. Development Environment

```bash
# Build and start services
docker-compose -f docker-compose.dev.yml up -d

# View logs
docker-compose -f docker-compose.dev.yml logs -f jenkins-dev

# Access Jenkins at http://localhost:8080
```

### 3. Staging Environment

```bash
# Build and start services
docker-compose -f docker-compose.stg.yml up -d

# View logs
docker-compose -f docker-compose.stg.yml logs -f jenkins-stg

# Access Jenkins at http://localhost:8081
```

### 4. Production Environment

```bash
# Build and start services (requires PRD_DB_PASSWORD)
docker-compose -f docker-compose.prd.yml up -d

# View logs
docker-compose -f docker-compose.prd.yml logs -f jenkins-prd

# Access Jenkins at http://localhost:8082
```

## 📊 Environment Specifications

| Aspect | Development | Staging | Production |
|--------|-------------|---------|-----------|
| **Jenkins Port** | 8080 | 8081 | 8082 |
| **Agent Port** | 50000 | 50001 | 50002 |
| **Memory (Heap)** | 512MB | 1024MB | 2048MB |
| **Database Port** | 5432 | 5433 | 5434 |
| **Restart Policy** | unless-stopped | unless-stopped | always |
| **Health Check** | 30s interval | 30s interval | 60s interval |
| **Logging** | DEBUG | INFO | WARN |

## 🔧 Included Features

- **Jenkins Latest** with Java 21 & Maven
- **Docker-in-Docker** support for containerized builds
- **PostgreSQL 16** for each environment
- **Git & GitHub** integration
- **BlueOcean** UI for better pipeline visualization
- **Health Checks** for automatic monitoring
- **Volume Persistence** across container restarts
- **Multi-Plugin Support**:
  - Pipeline, Docker, Maven, Gradle
  - GitHub, Slack, Email integrations
  - Performance monitoring & metrics
  - JUnit & Cobertura code coverage

## 📦 Available Jenkins Plugins

- workflow-aggregator (Pipeline support)
- blueocean (Modern UI)
- docker-plugin (Docker integration)
- maven-plugin (Maven builds)
- git & github (SCM)
- slack & email-ext (Notifications)
- prometheus (Metrics)
- And more...

## 🗑️ Cleanup Commands

```bash
# Stop all services (Dev)
docker-compose -f docker-compose.dev.yml down

# Stop and remove volumes (Dev)
docker-compose -f docker-compose.dev.yml down -v

# Remove all Jenkins Docker images
docker rmi jenkins/jenkins:latest

# Remove all containers and networks
docker system prune -a
```

## 🔐 Security Considerations

### For Production:

1. **Always set strong database passwords** in `.env`
   ```bash
   export PRD_DB_PASSWORD='your_very_secure_password_here'
   ```

2. **Use environment-specific credentials** for:
   - GitHub tokens
   - Docker Hub access
   - Slack webhooks
   - Email credentials

3. **Configure Jenkins Security**:
   - Set up LDAP/SAML authentication
   - Use API tokens instead of passwords
   - Enable CSRF protection
   - Regular security audits

4. **Database Backups**:
   ```bash
   docker exec postgres-prd pg_dump -U prduser sqlvisualizer_prd > backup.sql
   ```

5. **SSL/TLS**:
   - Implement reverse proxy (Nginx/Traefik)
   - Use Let's Encrypt certificates
   - Configure Jenkins with HTTPS

## 📝 Useful Commands

### View Container Logs
```bash
# Follow logs in real-time
docker-compose -f docker-compose.dev.yml logs -f

# View logs from specific service
docker-compose -f docker-compose.dev.yml logs jenkins-dev
```

### Execute Commands in Container
```bash
# Access Jenkins container
docker exec -it jenkins-dev bash

# Run Maven command in Jenkins
docker exec jenkins-dev mvn clean install
```

### Database Management
```bash
# Access PostgreSQL CLI
docker exec -it postgres-dev psql -U devuser -d sqlvisualizer_dev

# Backup database
docker exec postgres-dev pg_dump -U devuser sqlvisualizer_dev > backup.sql

# Restore database
docker exec -i postgres-dev psql -U devuser sqlvisualizer_dev < backup.sql
```

### Container Health
```bash
# Check container status
docker-compose -f docker-compose.dev.yml ps

# Inspect container details
docker inspect jenkins-dev
```

## 🚨 Troubleshooting

### Jenkins won't start
```bash
# Check logs
docker-compose -f docker-compose.dev.yml logs jenkins-dev

# Verify Docker socket is accessible
docker exec jenkins-dev docker ps
```

### Database connection issues
```bash
# Test database connectivity
docker exec jenkins-dev bash -c 'apt-get install -y postgresql-client && psql -h postgres-dev -U devuser -d sqlvisualizer_dev'
```

### Port conflicts
```bash
# Find what's using a port
netstat -ano | findstr :8080  # Windows
lsof -i :8080                 # Linux/Mac
```

## 📚 Related Documentation

- [Jenkins Official Documentation](https://www.jenkins.io/doc/)
- [Docker Compose Reference](https://docs.docker.com/compose/compose-file/)
- [Configuration as Code (CasC)](https://github.com/jenkinsci/configuration-as-code-plugin)
- [PostgreSQL Docker Image](https://hub.docker.com/_/postgres)

## ✅ Pre-requisites

- Docker Engine 20.10+
- Docker Compose 2.0+
- At least 6GB free disk space
- 4GB RAM minimum (8GB recommended for production)

## 📞 Support

For issues or improvements, contact the development team or create an issue in the repository.
