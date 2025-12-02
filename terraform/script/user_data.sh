#!/bin/bash

set -e

echo "Updating system"
sudo apt-get update -y
sudo apt-get upgrade -y

echo "=== Installing required tools ==="

sudo apt-get install -y \
    apt-transport-https \
    ca-certificates \
    curl \
    software-properties-common \
    lsb-release \
    gnupg \
    git \
    ufw

echo "=== Adding Docker GPG key and repo ==="
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] \
  https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null


echo "=== Installing Docker Engine ==="
sudo apt-get update -y
sudo apt-get install -y docker-ce docker-ce-cli containerd.io

echo "=== Enabling Docker to start on boot ==="
sudo systemctl enable docker
sudo systemctl start docker

echo "=== Adding 'ubuntu' user to docker group ==="
sudo usermod -aG docker ubuntu

echo "=== Installing Docker Compose v2 (as plugin) ==="
DOCKER_CONFIG=${DOCKER_CONFIG:-$HOME/.docker}
mkdir -p $DOCKER_CONFIG/cli-plugins
curl -SL https://github.com/docker/compose/releases/download/v2.24.5/docker-compose-linux-x86_64 -o $DOCKER_CONFIG/cli-plugins/docker-compose
chmod +x $DOCKER_CONFIG/cli-plugins/docker-compose

echo "=== Verifying installation ==="
docker --version
docker compose version

echo "=== Setup complete! ==="