# User Service Helm Chart

Helm chart for deploying the DevLab User Service to Kubernetes.

## Overview

This chart manages the Kubernetes resources required by the User Service:

- Deployment
- Service
- Traefik IngressRoute

PostgreSQL, Kafka, and other infrastructure components are managed separately.

## Prerequisites

- Kubernetes cluster
- Helm 4+
- Task
- Existing `devlab` namespace
- Required Kubernetes Secret (`postgres-secret`)
- PostgreSQL and Kafka services available in the cluster

## Directory Structure

```text
user-service-helm/
├── Chart.yaml
├── values.yaml
├── values-development.yaml
├── Taskfile.yml
└── templates/
    ├── _helpers.tpl
    ├── deployment.yaml
    ├── service.yaml
    └── ingressroute.yaml
```

## Configuration

Environment-specific configuration is maintained through values files.

| File | Purpose |
|---|---|
| `values.yaml` | Default chart configuration |
| `values-development.yaml` | Development environment overrides |

## Usage

Run the following commands from this directory.

### Validate Chart

```bash
task lint
task template
task validate
```

### Deploy

```bash
task deploy
```

### Check Release

```bash
task status
task history
```

### Upgrade

```bash
task upgrade
```

### Rollback

```bash
task rollback
```

### Uninstall

```bash
task uninstall
```

See `Taskfile.yml` for all available tasks.

## Notes

- Tilt currently manages the local development deployment.
- Helm deployment should only be enabled after transferring resource ownership from Tilt.
- Do not manage the same Kubernetes resources with Tilt and Helm simultaneously.
- Database credentials are referenced from an existing Kubernetes Secret and are not stored in Helm values.
