# Jenkins Multi-Environment Docker Setup - COMPLETE GUIDE

## ✅ Setup Summary

Your Jenkins multi-environment deployment is fully configured! All necessary files have been created.

### 📦 Created Files & Structure

```
sqlvisualizer-core-api/
├── .dockerignore                    # Docker build exclusions
├── docker/
│   ├── .env.example                 # Environment template (copy to .env)
│   ├── .gitignore                   # Git ignores for docker directory
│   ├── README.md                    # Full documentation
│   ├── QUICK_START.md               # Quick reference guide
│   ├── PIPELINES.md                 # CI/CD pipeline examples
│   ├── docker-compose.dev.yml       # Development environment config
│   ├── docker-compose.stg.yml       # Staging environment config
│   ├── docker-compose.prd.yml       # Production environment config
│   ├── jenkins/
│   │   ├── Dockerfile              # Jenkins image with tools
│   │   ├── plugins.txt              # Jenkins plugins list
│   │   └── casc.yaml                # Configuration as Code
│   ├── postgres/
│   │   └── init-scripts/
│   │       └── 01-init.sql          # Database initialization
│   └── scripts/
│       ├── deploy.sh                # Bash deployment script
│       └── deploy.bat               # Windows deployment batch
```

## 🎯 Key Features Configured

### Environments
- **Development**: 8080, 512MB heap, debug logging
- **Staging**: 8081, 1024MB heap, info logging  
- **Production**: 8082, 2048MB heap, warning logging

### Technologies Included
✓ Jenkins (Latest)
✓ Java 21 & Maven (for Spring Boot)
✓ Node.js 18 (optional frontend builds)
✓ Docker-in-Docker support
✓ PostgreSQL 16 per environment
✓ Git & GitHub integration
✓ BlueOcean UI
✓ Slack & Email notifications
✓ Prometheus metrics

## 🚀 Getting Started (5 Minutes)

### Step 1: Prepare Environment
```bash
cd docker
cp .env.example .env
# Edit .env with your credentials (GitHub, Docker Hub, etc)
```

### Step 2: Start Development Environment
```bash
# Windows
cd scripts
deploy.bat dev up

# Linux/Mac
cd scripts
chmod +x deploy.sh
./deploy.sh dev up
```

### Step 3: Access Jenkins
- Jenkins: http://localhost:8080
- Get admin password:
  ```bash
  docker exec jenkins-dev bash -c 'cat /var/jenkins_home/secrets/initialAdminPassword'
  ```

### Step 4: Initial Setup
1. Paste admin password
2. Click "Install suggested plugins"
3. Create first admin user
4. Complete initial setup wizard

## 📊 Environment Comparison

| Feature | Dev | Staging | Production |
|---------|-----|---------|-----------|
| URL | localhost:8080 | localhost:8081 | localhost:8082 |
| Memory | 512MB | 1GB | 2GB |
| Database | postgres-dev | postgres-stg | postgres-prd |
| Auto Restart | unless-stopped | unless-stopped | always |
| Health Check | 30s | 30s | 60s |
| Logging Level | DEBUG | INFO | WARN |

## 📝 Usage Examples

### View Logs
```bash
docker-compose -f docker-compose.dev.yml logs -f jenkins-dev
```

### Access Database
```bash
docker exec -it postgres-dev psql -U devuser -d sqlvisualizer_dev
```

### Execute Maven Build
```bash
docker exec jenkins-dev ./mvnw clean install
```

### Backup Database
```bash
docker exec postgres-dev pg_dump -U devuser sqlvisualizer_dev > backup.sql
```

### Stop Environment
```bash
docker-compose -f docker-compose.dev.yml down
```

## 🔒 Security Best Practices

### For Production
1. **Always set PRD_DB_PASSWORD**:
   ```bash
   export PRD_DB_PASSWORD='your_very_secure_password'
   ```

2. **Use strong credentials** for:
   - GitHub tokens (use personal access tokens)
   - Docker Hub credentials
   - Database passwords

3. **Enable HTTPS/SSL**:
   - Use reverse proxy (Nginx/Traefik)
   - Implement Let's Encrypt certificates

4. **Regular backups**:
   ```bash
   # Schedule daily backups
   docker exec postgres-prd pg_dump -U prduser sqlvisualizer_prd > prd_backup_$(date +%Y%m%d).sql
   ```

5. **Monitor resources**:
   ```bash
   docker stats
   ```

## 🔧 Advanced Configuration

### Add Custom Plugins
Edit `docker/jenkins/plugins.txt`:
```
plugin-name:version
another-plugin:latest
```
Then rebuild: `docker-compose -f docker-compose.dev.yml up --build`

### Environment-Specific Configuration
Jenkins Configuration as Code (CasC) is enabled:
- Edit `docker/jenkins/casc.yaml`
- Changes apply on Jenkins restart

### Custom Database Schema
Modify `docker/postgres/init-scripts/01-init.sql`
- Runs automatically on first start
- Add more .sql files for complex setups

### Resource Limits
In `docker-compose.yml`, add:
```yaml
deploy:
  resources:
    limits:
      cpus: '2'
      memory: 2G
    reservations:
      cpus: '1'
      memory: 1G
```

## 📚 Documentation Files

| File | Purpose |
|------|---------|
| `README.md` | Complete documentation |
| `QUICK_START.md` | Quick reference guide |
| `PIPELINES.md` | CI/CD pipeline examples |
| `.env.example` | Environment variables template |

## 🐛 Troubleshooting

### Jenkins won't start
```bash
docker-compose -f docker-compose.dev.yml logs jenkins-dev
# Check: disk space, memory, port conflicts
```

### Database connection failed
```bash
docker exec jenkins-dev curl -v postgresql://postgres-dev:5432
```

### Port already in use
```bash
# Windows
netstat -ano | findstr :8080
# Linux
lsof -i :8080
```

### Docker socket access denied
```bash
docker exec jenkins-dev docker ps
# If fails, rebuild with proper Docker permissions
```

## 🎓 Next Steps

1. **Setup Git Webhook**: Configure GitHub to auto-trigger builds
2. **Create Pipelines**: Use examples from `PIPELINES.md`
3. **Configure Notifications**: Setup Slack/Email
4. **Add Build Parameters**: Customize for your workflow
5. **Implement Backups**: Schedule automatic backups
6. **Monitor Performance**: Use Prometheus metrics
7. **Document Secrets**: Use Jenkins Credentials Manager

## 📞 Support & Resources

- Jenkins Docs: https://www.jenkins.io/doc/
- Docker Compose: https://docs.docker.com/compose/
- PostgreSQL: https://www.postgresql.org/docs/
- Spring Boot: https://spring.io/projects/spring-boot

## ✨ Summary

Your complete multi-environment Jenkins setup is ready! 

**Quick commands**:
```bash
# Development
docker-compose -f docker-compose.dev.yml up -d

# Staging  
docker-compose -f docker-compose.stg.yml up -d

# Production
docker-compose -f docker-compose.prd.yml up -d
```

All environments are isolated, persistent, and production-ready! 🎉
