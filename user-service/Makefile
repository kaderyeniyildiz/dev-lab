SHELL := /bin/bash
.DEFAULT_GOAL := help

# ==========================
# Project Configuration
# ==========================

MAKEFILE_DIR := $(dir $(abspath $(lastword $(MAKEFILE_LIST))))
REPO_DIR := $(abspath $(MAKEFILE_DIR)/..)

DOCKER_DIR := $(MAKEFILE_DIR)docker

COMPOSE_FILE := $(DOCKER_DIR)/docker-compose.yml
COMPOSE_DEV_FILE := $(DOCKER_DIR)/docker-compose-dev.yml
COMPOSE_DEBUG_FILE := $(DOCKER_DIR)/docker-compose-debug.yml
COMPOSE_TEST_FILE := $(DOCKER_DIR)/docker-compose-test.yml

SWARM_FILE := $(DOCKER_DIR)/docker-stack.yml
PORTAINER_STACK_FILE := $(DOCKER_DIR)/portainer-agent-stack.yml

IMAGE_NAME := kaderyeniyildiz/user-service
IMAGE_TAG ?= latest
LOCAL_IMAGE := user-service:$(IMAGE_TAG)

STACK_NAME := devlab
USER_SERVICE := $(STACK_NAME)_user-service

COMPOSE := docker compose --project-directory $(MAKEFILE_DIR) -f $(COMPOSE_FILE)

# ==========================
# Help
# ==========================

.PHONY: help

help:
	@echo "DevLab - Available Commands"
	@echo ""
	@echo "Docker Compose:"
	@echo "  make compose-config"
	@echo "  make compose-build"
	@echo "  make compose-up"
	@echo "  make compose-up-build"
	@echo "  make compose-down"
	@echo "  make compose-ps"
	@echo "  make compose-logs"
	@echo "  make dev"
	@echo "  make debug"
	@echo "  make test"
	@echo ""
	@echo "Docker Image:"
	@echo "  make docker-build"
	@echo "  make docker-images"
	@echo "  make docker-push"
	@echo "  make docker-security-scan"
	@echo ""
	@echo "Docker Swarm:"
	@echo "  make swarm-init"
	@echo "  make swarm-config"
	@echo "  make deploy"
	@echo "  make stack-status"
	@echo "  make stack-ps"
	@echo "  make stack-remove"
	@echo ""
	@echo "Portainer (Docker Swarm):"
	@echo "  make portainer-deploy"
	@echo "  make portainer-status"
	@echo "  make portainer-update"
	@echo ""
	@echo "Utilities:"
	@echo "  make docker-ps"
	@echo "  make docker-volumes"
	@echo "  make docker-networks"
	@echo "  make docker-disk-usage"

# ==========================
# Docker Compose
# ==========================

.PHONY: compose-build compose-up compose-up-build \
        compose-down compose-ps compose-restart \
        compose-logs compose-logs-user compose-config \
        dev debug test

compose-build:
	$(COMPOSE) build

compose-up:
	$(COMPOSE) up -d

compose-up-build:
	$(COMPOSE) up -d --build

compose-down:
	$(COMPOSE) down

compose-ps:
	$(COMPOSE) ps

compose-restart:
	$(COMPOSE) restart

compose-logs:
	$(COMPOSE) logs -f

compose-logs-user:
	$(COMPOSE) logs -f user-service

# Validate all Compose configurations
compose-config:
	@set -e;
	echo "Checking base Compose...";
	$(COMPOSE) config --quiet;
	echo "SUCCESS: Base Compose";
	echo "";
	echo "Checking development Compose...";
	$(COMPOSE) -f $(COMPOSE_DEV_FILE) config --quiet;
	echo "SUCCESS: Development Compose";
	echo "";
	echo "Checking debug Compose...";
	$(COMPOSE) -f $(COMPOSE_DEV_FILE) -f $(COMPOSE_DEBUG_FILE) config --quiet;
	echo "SUCCESS: Debug Compose";
	echo "";
	echo "Checking test Compose...";
	$(COMPOSE) -f $(COMPOSE_DEV_FILE) -f $(COMPOSE_TEST_FILE) config --quiet;
	echo "SUCCESS: Test Compose";
	echo "";
	echo "All Compose configurations are valid!"

# Development environment
dev:
	$(COMPOSE) -f $(COMPOSE_DEV_FILE) up -d --build

# Development environment with remote debugging
debug:
	$(COMPOSE) \
		-f $(COMPOSE_DEV_FILE) \
		-f $(COMPOSE_DEBUG_FILE) \
		up -d --build user-service

# Run tests inside Docker
test:
	$(COMPOSE) \
		-f $(COMPOSE_DEV_FILE) \
		-f $(COMPOSE_TEST_FILE) \
		run --rm --no-deps user-service

# ==========================
# Docker Images
# ==========================

.PHONY: docker-build docker-images docker-push docker-security-scan

docker-build:
	docker build -f $(DOCKER_DIR)/Dockerfile -t $(LOCAL_IMAGE) $(REPO_DIR)

docker-images:
	docker image ls

# Push image to Docker Hub
docker-push:
	docker tag $(LOCAL_IMAGE) $(IMAGE_NAME):$(IMAGE_TAG)
	docker push $(IMAGE_NAME):$(IMAGE_TAG)

docker-security-scan:
	trivy image --severity HIGH,CRITICAL $(LOCAL_IMAGE)

# ==========================
# Docker Utilities
# ==========================

.PHONY: docker-ps docker-volumes docker-networks docker-disk-usage

docker-ps:
	docker ps -a

docker-volumes:
	docker volume ls

docker-networks:
	docker network ls

docker-disk-usage:
	docker system df

# ==========================
# Docker Swarm
# ==========================

.PHONY: swarm-init swarm-config deploy stack-status stack-ps \
        stack-remove service-ps logs logs-tail logs-follow \
        secrets-create secrets-list secrets-remove \
        container-id container-logs container-inspect \
        container-env healthcheck healthcheck-status \

swarm-init:
	docker swarm init

swarm-config:
	docker stack config -c $(SWARM_FILE) > /dev/null
	@echo "Docker Stack configuration is valid!"

deploy:
	docker stack deploy -c $(SWARM_FILE) $(STACK_NAME)

stack-status:
	docker stack services $(STACK_NAME)

stack-ps:
	docker stack ps $(STACK_NAME)

stack-remove:
	docker stack rm $(STACK_NAME)

service-ps:
	docker service ps $(USER_SERVICE)

# ==========================
# Docker Swarm Secrets
# ==========================

secrets-create:
	set -a; source $(MAKEFILE_DIR).env; set +a;
	printf '%s' "$$DB_USERNAME" | docker secret create db_username -;
	printf '%s' "$$DB_PASSWORD" | docker secret create db_password -

secrets-list:
	docker secret ls

secrets-remove:
	docker secret rm db_username db_password

# ==========================
# Docker Swarm Logs
# ==========================

logs:
	docker service logs $(USER_SERVICE)

logs-tail:
	docker service logs --tail 100 $(USER_SERVICE)

logs-follow:
	docker service logs -f $(USER_SERVICE)

# ==========================
# Docker Swarm Container
# ==========================

container-id:
	@docker ps --filter name=$(USER_SERVICE) --format '{{.ID}}' | head -n 1

container-logs:
	@docker logs $$(docker ps --filter name=$(USER_SERVICE) --format '{{.ID}}' | head -n 1)

container-inspect:
	@docker inspect $$(docker ps --filter name=$(USER_SERVICE) --format '{{.ID}}' | head -n 1)

container-env:
	@docker exec $$(docker ps --filter name=$(USER_SERVICE) --format '{{.ID}}' | head -n 1) printenv

# ==========================
# Docker Swarm Healthchecks
# ==========================

healthcheck:
	@docker inspect $$(docker ps --filter name=$(USER_SERVICE) --format '{{.ID}}' | head -n 1) --format '{{json .State.Health.Log}}'

healthcheck-status:
	@docker inspect $$(docker ps --filter name=$(USER_SERVICE) --format '{{.ID}}' | head -n 1) --format '{{.State.Health.Status}}'

# ==========================
# Portainer - Docker Swarm
# ==========================

.PHONY: portainer-deploy portainer-status portainer-update

portainer-deploy:
	docker stack deploy -c $(PORTAINER_STACK_FILE) portainer

portainer-status:
	docker stack services portainer

portainer-update:
	docker service update --force portainer_portainer