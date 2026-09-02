# Quick Reference Guide

## 🚀 One-Minute Start

### Windows (CMD)
```batch
cd docker\scripts
deploy.bat dev up
```

### Linux/Mac (Bash)
```bash
cd docker/scripts
chmod +x deploy.sh
./deploy.sh dev up
```

## 📱 Access Jenkins

| Environment | URL | Port |
|------------|-----|------|
| Development | http://localhost:8080 | 8080 |
| Staging | http://localhost:8081 | 8081 |
| Production | http://localhost:8082 | 8082 |

## 🗂️ Database Access

```bash
# Development
docker exec -it postgres-dev psql -U devuser -d sqlvisualizer_dev

# Staging
docker exec -it postgres-stg psql -U stguser -d sqlvisualizer_stg

# Production
docker exec -it postgres-prd psql -U prduser -d sqlvisualizer_prd
```

## 📊 Container Management

```bash
# View all running containers
docker ps

# View container logs
docker-compose -f docker-compose.dev.yml logs -f

# Stop all containers
docker-compose -f docker-compose.dev.yml down

# Remove everything
docker-compose -f docker-compose.dev.yml down -v
```

## 🔧 Useful Docker Commands

```bash
# Execute command in container
docker exec -it jenkins-dev bash

# View container info
docker inspect jenkins-dev

# Monitor resources
docker stats

# Update image
docker-compose -f docker-compose.dev.yml up --build
```

## ⚙️ Common Tasks

### First Time Setup
1. Copy `.env.example` to `.env`
2. Update credentials in `.env`
3. Run: `docker-compose -f docker-compose.dev.yml up -d`
4. Wait 60 seconds for Jenkins to start
5. Access at http://localhost:8080

### Jenkins Admin Password (First Run)
```bash
docker exec jenkins-dev bash -c 'cat /var/jenkins_home/secrets/initialAdminPassword'
```

### Backup Database
```bash
docker exec postgres-dev pg_dump -U devuser sqlvisualizer_dev > backup.sql
```

### Restore Database
```bash
docker exec -i postgres-dev psql -U devuser sqlvisualizer_dev < backup.sql
```

### View Plugin List
```bash
docker exec -it jenkins-dev bash
ls -la /var/jenkins_home/plugins
```

## 🐛 Debug Mode

```bash
# Enable debug logging
export LOG_LEVEL=DEBUG

# Check Jenkins version
docker exec jenkins-dev java -jar /usr/share/jenkins/jenkins.war --version

# List installed plugins
docker exec jenkins-dev ls /var/jenkins_home/plugins/
```

## 🔐 Security

### Change Admin Password
1. Navigate to Jenkins Dashboard
2. Click on your username (top-right)
3. Select "Configure"
4. Update password and save

### Backup Jenkins Config
```bash
docker exec jenkins-dev tar -czf /tmp/jenkins-backup.tar.gz /var/jenkins_home
docker cp jenkins-dev:/tmp/jenkins-backup.tar.gz ./jenkins-backup.tar.gz
```

### Restore Jenkins Config
```bash
docker cp ./jenkins-backup.tar.gz jenkins-dev:/tmp/
docker exec jenkins-dev tar -xzf /tmp/jenkins-backup.tar.gz -C /
docker restart jenkins-dev
```

## 📈 Monitoring

### CPU & Memory Usage
```bash
docker stats jenkins-dev postgres-dev
```

### Network Connectivity Test
```bash
docker exec jenkins-dev curl http://postgres-dev:5432
docker exec postgres-dev pg_isready -U devuser
```

### Port Availability
```bash
# Windows
netstat -ano | findstr :8080

# Linux/Mac
lsof -i :8080
```

## 🆘 Troubleshooting Checklist

- [ ] Docker daemon is running
- [ ] Ports 8080, 8081, 8082 are available
- [ ] `.env` file exists with credentials
- [ ] Sufficient disk space (6GB minimum)
- [ ] Sufficient RAM (4GB minimum)

## 📚 Documentation Links

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Reference](https://docs.docker.com/compose/compose-file/)
- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

## 💡 Pro Tips

1. **Speed up builds**: Use Docker volume mounts for Maven cache
2. **Multi-branch pipelines**: Configure in Jenkins UI
3. **Environment variables**: Define in `.env` file
4. **Health checks**: Automatically restart failed containers
5. **Persistent storage**: Use named volumes (already configured)

## 🎯 Next Steps

1. Configure GitHub webhook for automatic builds
2. Set up Slack notifications
3. Add environment-specific build parameters
4. Create shared Jenkins libraries
5. Set up database backups schedule
