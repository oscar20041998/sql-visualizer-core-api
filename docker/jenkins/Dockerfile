FROM jenkins/jenkins:latest

USER root

# Install essential tools
RUN apt-get update && apt-get install -y \
    git \
    maven \
    openjdk-21-jdk \
    curl \
    wget \
    unzip \
    docker.io \
    sudo \
    && rm -rf /var/lib/apt/lists/*

# Install Node.js (optional, for frontend builds)
RUN curl -fsSL https://deb.nodesource.com/setup_18.x | bash - && \
    apt-get install -y nodejs && \
    rm -rf /var/lib/apt/lists/*

# Add jenkins user to docker group and allow sudo
RUN usermod -aG docker jenkins && \
    echo "jenkins ALL=(ALL) NOPASSWD: ALL" >> /etc/sudoers

USER jenkins

# Copy plugins file
COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli -f /usr/share/jenkins/ref/plugins.txt

ENV CASC_JENKINS_CONFIG=/usr/share/jenkins/ref/casc.yaml

EXPOSE 8080 50000
