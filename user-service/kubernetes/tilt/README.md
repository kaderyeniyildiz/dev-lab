# User Service - Tilt

Tilt configuration for local Kubernetes development of the DevLab User Service.

## Overview

Tilt automates the local development workflow by:

- Building Docker images.
- Deploying Kubernetes resources.
- Detecting source code changes.
- Updating application deployments.
- Providing centralized logs and resource status.

## Prerequisites

- Docker Desktop
- Kubernetes cluster (kind)
- kubectl
- Tilt
- Task

## Usage

Start the development environment:

```bash
tilt up
```

Stop Tilt:

```bash
tilt down
```

Tilt provides a web UI to monitor resource status, build output, and application logs.

## Development Workflow

1. Start Tilt using `tilt up`.
2. Make changes to the User Service code.
3. Tilt detects changes and updates the application.
4. Monitor deployment status and logs through the Tilt UI.

## Notes

- Tilt is intended for local development.
- Tilt manages the local User Service Kubernetes deployment.
- Do not manage the same Kubernetes resources with Helm simultaneously.
- Helm configuration is maintained separately in `user-service-helm/`.
