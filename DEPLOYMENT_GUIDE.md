# Movie Booking Application - Deployment Guide

## Overview
This document covers the deployment process for the Movie Booking Application, including:
- Task 8: Jenkins Pipeline Project Creation with Git SCM
- Task 9: AWS EC2, SSH/CloudShell Connection, Tool Configuration
- Task 10: Jenkins Pipeline Build

---

## Task 8: Jenkins Pipeline Project Creation with Git SCM

### Step 1: Install Jenkins
```bash
# On Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk -y
wget -q -O - https://pkg.jenkins.io/debian/jenkins.io.key | sudo apt-key add -
sudo sh -c 'echo deb http://pkg.jenkins.io/debian-stable binary/ > /etc/apt/sources.list.d/jenkins.list'
sudo apt update
sudo apt install jenkins -y
sudo systemctl start jenkins
sudo systemctl enable jenkins
```

### Step 2: Access Jenkins
1. Open browser: `http://your-server-ip:8080`
2. Get initial admin password:
```bash
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```
3. Install suggested plugins
4. Create admin user

### Step 3: Create Pipeline Project with Git SCM

1. **Create New Item**
   - Click "New Item" on Jenkins dashboard
   - Enter name: `movie-booking-pipeline`
   - Select "Pipeline"
   - Click OK

2. **Configure Pipeline**
   - **General Section:**
     - ✅ GitHub project: `https://github.com/username/movie-booking`
     - ✅ Discard old builds: Keep 10 builds
   
   - **Build Triggers:**
     - ✅ GitHub hook trigger for GITScm polling
     - ✅ Poll SCM: `H/5 * * * *` (every 5 minutes)
   
   - **Pipeline Section:**
     - Definition: `Pipeline script from SCM`
     - SCM: `Git`
     - Repository URL: `https://github.com/username/movie-booking.git`
     - Credentials: Add GitHub credentials
     - Branch: `*/main`
     - Script Path: `Jenkinsfile`

3. **Save and Build**

### Step 4: Configure GitHub Webhook
1. Go to GitHub repository → Settings → Webhooks
2. Add webhook:
   - Payload URL: `http://jenkins-server:8080/github-webhook/`
   - Content type: `application/json`
   - Events: Push events, Pull request events

---

## Task 9: AWS EC2, SSH/CloudShell Connection, Tool Configuration

### Step 1: Launch EC2 Instance

1. **Login to AWS Console**
   - Navigate to EC2 Dashboard
   - Click "Launch Instance"

2. **Configure Instance**
   ```
   Name: movie-booking-server
   AMI: Ubuntu Server 22.04 LTS
   Instance Type: t2.medium (or t2.micro for testing)
   Key Pair: Create new → "movie-booking-key" → Download .pem file
   
   Network Settings:
   - VPC: Default
   - Auto-assign public IP: Enable
   - Security Group: Create new
     - SSH (22): My IP
     - HTTP (80): Anywhere
     - HTTPS (443): Anywhere
     - Custom TCP (4200): Anywhere (Angular)
     - Custom TCP (8080): Anywhere (Backend)
     - Custom TCP (3306): My IP (MySQL - optional)
   
   Storage: 20 GB gp3
   ```

3. **Launch Instance**

### Step 2: SSH Connection to EC2

**Option A: Using Terminal (Mac/Linux)**
```bash
# Set correct permissions for key file
chmod 400 movie-booking-key.pem

# Connect to EC2 instance
ssh -i "movie-booking-key.pem" ubuntu@<EC2-PUBLIC-IP>

# Example:
ssh -i "movie-booking-key.pem" ubuntu@54.123.456.789
```

**Option B: Using AWS CloudShell**
```bash
# Open CloudShell from AWS Console (>_ icon in top navigation)

# Connect using EC2 Instance Connect
aws ec2-instance-connect ssh --instance-id i-0123456789abcdef0

# Or use Systems Manager Session Manager
aws ssm start-session --target i-0123456789abcdef0
```

**Option C: Using PuTTY (Windows)**
1. Convert .pem to .ppk using PuTTYgen
2. Open PuTTY
3. Host: `ubuntu@<EC2-PUBLIC-IP>`
4. Connection → SSH → Auth → Browse for .ppk file
5. Click Open

### Step 3: Tool Configuration on EC2

```bash
# Update system packages
sudo apt update && sudo apt upgrade -y

# Install Java 17
sudo apt install openjdk-17-jdk -y
java -version

# Install Node.js 18
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install nodejs -y
node -v
npm -v

# Install Angular CLI
sudo npm install -g @angular/cli@17

# Install Docker
sudo apt install docker.io -y
sudo systemctl start docker
sudo systemctl enable docker
sudo usermod -aG docker ubuntu

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
docker-compose --version

# Install MySQL Client
sudo apt install mysql-client -y

# Install Git
sudo apt install git -y

# Install Maven
sudo apt install maven -y
mvn -version

# Install Nginx (optional, for reverse proxy)
sudo apt install nginx -y

# Verify installations
echo "=== Installation Summary ==="
java -version
node -v
npm -v
docker --version
docker-compose --version
git --version
mvn -version
```

### Step 4: Configure Jenkins Agent on EC2 (Optional)

```bash
# On EC2 instance, install Jenkins agent
sudo mkdir -p /var/jenkins
sudo chown ubuntu:ubuntu /var/jenkins

# Download agent JAR from Jenkins server
wget http://jenkins-server:8080/jnlpJars/agent.jar -O /var/jenkins/agent.jar

# Run agent (replace with your Jenkins server details)
java -jar /var/jenkins/agent.jar \
  -jnlpUrl http://jenkins-server:8080/computer/ec2-agent/slave-agent.jnlp \
  -secret <SECRET_TOKEN> \
  -workDir "/var/jenkins"
```

### Step 5: Security Group Configuration

| Type | Protocol | Port Range | Source | Description |
|------|----------|------------|--------|-------------|
| SSH | TCP | 22 | My IP | SSH access |
| HTTP | TCP | 80 | 0.0.0.0/0 | Web traffic |
| HTTPS | TCP | 443 | 0.0.0.0/0 | Secure web |
| Custom TCP | TCP | 4200 | 0.0.0.0/0 | Angular dev |
| Custom TCP | TCP | 8080 | 0.0.0.0/0 | Java backend |
| Custom TCP | TCP | 3306 | My IP | MySQL |

---

## Task 10: Jenkins Pipeline Build

### Step 1: Trigger Pipeline Build

**Manual Trigger:**
1. Go to Jenkins Dashboard
2. Click on `movie-booking-pipeline`
3. Click "Build Now"

**Automatic Trigger:**
- Push code to GitHub repository
- Webhook triggers build automatically

### Step 2: Monitor Build Progress

1. **View Console Output**
   - Click on build number (e.g., #1)
   - Click "Console Output"
   - Watch real-time logs

2. **Pipeline Stages View**
   - Click on build
   - View graphical stage representation
   - Check status of each stage:
     - ✅ Checkout
     - ✅ Install Dependencies
     - ✅ Build Frontend
     - ✅ Frontend Tests
     - ✅ Build Backend
     - ✅ Backend Tests
     - ✅ Build Docker Images
     - ✅ Push Images
     - ✅ Deploy to EC2

### Step 3: Verify Deployment

```bash
# SSH into EC2
ssh -i "movie-booking-key.pem" ubuntu@<EC2-PUBLIC-IP>

# Check running containers
docker ps

# Expected output:
# CONTAINER ID   IMAGE                              STATUS          PORTS
# abc123         movie-booking-frontend:latest      Up 2 minutes    0.0.0.0:4200->80/tcp
# def456         movie-booking-backend:latest       Up 2 minutes    0.0.0.0:8080->8080/tcp
# ghi789         mysql:8.0                          Up 3 minutes    0.0.0.0:3306->3306/tcp

# Check application logs
docker logs movie-booking-frontend
docker logs movie-booking-backend

# Test endpoints
curl http://localhost:4200
curl http://localhost:8080/api/movies
```

### Step 4: Access Application

- **Frontend:** `http://<EC2-PUBLIC-IP>:4200`
- **Backend API:** `http://<EC2-PUBLIC-IP>:8080/api/movies`

---

## Quick Reference Commands

### Docker Commands
```bash
# Build images
docker build -t movie-booking-frontend -f Dockerfile.frontend .
docker build -t movie-booking-backend -f Dockerfile.backend ./backend

# Run containers
docker-compose up -d

# Stop containers
docker-compose down

# View logs
docker-compose logs -f

# Restart services
docker-compose restart
```

### Jenkins Pipeline Commands
```bash
# Trigger build via CLI
curl -X POST http://jenkins-server:8080/job/movie-booking-pipeline/build \
  --user admin:api-token

# Get build status
curl http://jenkins-server:8080/job/movie-booking-pipeline/lastBuild/api/json
```

### AWS CLI Commands
```bash
# List EC2 instances
aws ec2 describe-instances --query 'Reservations[*].Instances[*].[InstanceId,State.Name,PublicIpAddress]'

# Start instance
aws ec2 start-instances --instance-ids i-0123456789abcdef0

# Stop instance
aws ec2 stop-instances --instance-ids i-0123456789abcdef0

# Get instance public IP
aws ec2 describe-instances --instance-ids i-0123456789abcdef0 \
  --query 'Reservations[0].Instances[0].PublicIpAddress' --output text
```

---

## Troubleshooting

### Common Issues

1. **Build fails at npm install**
   - Check Node.js version compatibility
   - Clear npm cache: `npm cache clean --force`

2. **Docker permission denied**
   - Add user to docker group: `sudo usermod -aG docker $USER`
   - Logout and login again

3. **EC2 connection timeout**
   - Check security group rules
   - Verify instance is running
   - Check key file permissions (chmod 400)

4. **Application not accessible**
   - Check if containers are running: `docker ps`
   - Check container logs: `docker logs <container-name>`
   - Verify ports are open in security group

---

## Architecture Diagram

```
                    ┌─────────────────────────────────────────────────────────┐
                    │                     AWS Cloud                            │
                    │                                                          │
┌──────────┐        │    ┌──────────────────────────────────────────────┐     │
│  GitHub  │──push──│───▶│              Jenkins Server                  │     │
│   Repo   │        │    │  ┌────────────────────────────────────────┐ │     │
└──────────┘        │    │  │         Pipeline Stages:               │ │     │
                    │    │  │  1. Checkout Code                      │ │     │
                    │    │  │  2. Build Frontend (Angular)           │ │     │
                    │    │  │  3. Build Backend (Java)               │ │     │
                    │    │  │  4. Run Tests                          │ │     │
                    │    │  │  5. Build Docker Images                │ │     │
                    │    │  │  6. Push to Registry                   │ │     │
                    │    │  │  7. Deploy to EC2                      │ │     │
                    │    │  └────────────────────────────────────────┘ │     │
                    │    └──────────────────────────────────────────────┘     │
                    │                         │                                │
                    │                         │ SSH Deploy                     │
                    │                         ▼                                │
                    │    ┌──────────────────────────────────────────────┐     │
                    │    │              EC2 Instance                    │     │
                    │    │  ┌─────────────────────────────────────────┐│     │
                    │    │  │           Docker Compose                ││     │
                    │    │  │  ┌─────────┐ ┌─────────┐ ┌──────────┐  ││     │
                    │    │  │  │Frontend │ │ Backend │ │  MySQL   │  ││     │
                    │    │  │  │ :4200   │ │  :8080  │ │  :3306   │  ││     │
                    │    │  │  └─────────┘ └─────────┘ └──────────┘  ││     │
                    │    │  └─────────────────────────────────────────┘│     │
                    │    └──────────────────────────────────────────────┘     │
                    └─────────────────────────────────────────────────────────┘
                                              │
                                              │ HTTP/HTTPS
                                              ▼
                                        ┌───────────┐
                                        │   Users   │
                                        └───────────┘
```

---

## Summary

This deployment guide covers:
- ✅ Task 8: Jenkins Pipeline with Git SCM integration
- ✅ Task 9: AWS EC2 setup, SSH connection, and tool configuration
- ✅ Task 10: Running Jenkins Pipeline builds and verification

For any issues, check the troubleshooting section or review Jenkins console logs.
