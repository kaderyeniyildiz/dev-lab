# Docker

Docker notes and commands for the DevLab User Service project.

## 1. Docker Environment

### Check Docker installation

```bash
docker --version
docker compose version
docker info
```

### Docker Desktop

Docker Desktop is used to run containers locally on macOS.

Official documentation: https://docs.docker.com/desktop/

## 2. Docker Images

### List images

```bash
docker images
docker image ls
```

### Build an image

```bash
docker build -t user-service:latest -f docker/Dockerfile .
```

### Tag an image

```bash
docker tag user-service:latest kaderyeniyildiz/user-service:latest
```

### Push an image

```bash
docker push kaderyeniyildiz/user-service:latest
```

### Remove an image

```bash
docker rmi user-service:latest
```

## 3. Dockerfile

Dockerfile defines how an application image is built.

Important concepts:

- `FROM`: Base image.
- `WORKDIR`: Working directory.
- `COPY`: Copy files into the image.
- `RUN`: Execute commands during image build.
- `ENV`: Define environment variables.
- `EXPOSE`: Document the container port.
- `ENTRYPOINT`: Define the main container process.
- `CMD`: Provide default command arguments.

### Build an image

```bash
docker build -t user-service:latest -f docker/Dockerfile .
```

### Build without cache

```bash
docker build --no-cache -t user-service:latest -f docker/Dockerfile .
```

## 4. Docker Compose

Docker Compose is used to define and manage multi-container applications.

### Start services

```bash
docker compose -f docker/docker-compose.yml up -d
```

### Stop services

```bash
docker compose -f docker/docker-compose.yml stop
```

### Stop and remove containers

```bash
docker compose -f docker/docker-compose.yml down
```

### Rebuild and start

```bash
docker compose -f docker/docker-compose.yml up -d --build
```

### List services

```bash
docker compose -f docker/docker-compose.yml ps
```

### View logs

```bash
docker compose -f docker/docker-compose.yml logs -f
```

### Execute a command inside a service

```bash
docker compose -f docker/docker-compose.yml exec <service-name> sh
```

## 5. Container Management

### List running containers

```bash
docker ps
```

### List all containers

```bash
docker ps -a
```

### Start and stop containers

```bash
docker start <container-name>
docker stop <container-name>
```

### Restart a container

```bash
docker restart <container-name>
```

### Remove a container

```bash
docker rm <container-name>
```

### Inspect a container

```bash
docker inspect <container-name>
```

### View container logs

```bash
docker logs -f <container-name>
```

### Execute a command inside a container

```bash
docker exec -it <container-name> sh
```

## 6. Docker Networking

Docker networks allow containers to communicate with each other.

### List networks

```bash
docker network ls
```

### Inspect a network

```bash
docker network inspect <network-name>
```

### Create a network

```bash
docker network create devlab-network
```

### Remove a network

```bash
docker network rm devlab-network
```

Containers attached to the same user-defined bridge network can communicate using their container or service names.

## 7. Docker Volumes

Volumes persist data independently of container lifecycle.

### List volumes

```bash
docker volume ls
```

### Inspect a volume

```bash
docker volume inspect <volume-name>
```

### Create a volume

```bash
docker volume create devlab-data
```

### Remove a volume

```bash
docker volume rm <volume-name>
```

**Important:** Removing a container does not automatically remove its named volumes. However, `docker compose down -v` removes Compose-managed volumes and can cause data loss.

## 8. Docker Cleanup

### Remove stopped containers

```bash
docker container prune
```

### Remove unused images

```bash
docker image prune
```

### Remove unused networks

```bash
docker network prune
```

### Check Docker disk usage

```bash
docker system df
```

### Clean unused Docker resources

```bash
docker system prune
```

Be careful with cleanup commands, especially when working with persistent database volumes.

## 9. Docker Stack and Swarm

Docker Swarm is Docker's native container orchestration solution.

### Check Swarm status

```bash
docker info
```

### Initialize Swarm

```bash
docker swarm init
```

### List nodes

```bash
docker node ls
```

### Deploy a stack

```bash
docker stack deploy -c docker/docker-stack.yml devlab
```

### List stacks

```bash
docker stack ls
```

### List services

```bash
docker stack services devlab
```

### Remove a stack

```bash
docker stack rm devlab
```

Note: Docker Swarm is kept as a learning reference. The current DevLab orchestration environment uses Kubernetes.

## 10. Useful References

- Docker documentation: https://docs.docker.com/
- Dockerfile reference: https://docs.docker.com/reference/dockerfile/
- Docker Compose: https://docs.docker.com/compose/
- Docker networking: https://docs.docker.com/engine/network/
- Docker volumes: https://docs.docker.com/engine/storage/volumes/
- Docker Swarm: https://docs.docker.com/engine/swarm/