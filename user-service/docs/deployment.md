# Kubernetes Deployment

This directory contains Kubernetes deployment and GitOps configuration examples for the User Service.

These configurations are maintained for learning purposes and are not currently part of the active deployment workflow.

## Directory Structure

- `Taskfile.yml`: Main Taskfile that includes the GitHub Actions and Kluctl GitOps tasks.
- `github-actions/`: Helper tasks for generating version tags and updating Docker image tags.
- `kluctl-gitops/`: GitOps configuration and deployment tasks using Kluctl.

## Task Commands

Run commands from the repository root.

### GitHub Actions Helpers

Generate a version tag:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml github-actions:generate-version-tag
```

Update the Kubernetes image tag:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml github-actions:update-image-tag NEW_TAG=abc123
```

### Kluctl GitOps

Preview deployment changes:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml kluctl-gitops:diff
```

Deploy Kluctl GitOps configuration:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml kluctl-gitops:deploy
```

## Deployment Flow

1. GitHub Actions builds and tests the application.
2. Docker image is built, scanned and pushed to Docker Hub.
3. The image tag is updated in the Kubernetes Deployment manifest.
4. Kluctl GitOps Controller monitors the Git repository.
5. Kubernetes resources are reconciled based on the Git configuration.

## Technologies

- Kubernetes
- Kluctl
- Task
- GitHub Actions
- Docker

## Notes

- Active Kubernetes manifests are maintained in `../user-service/`.
- The GitHub Actions CI workflow is located in the repository root under `.github/workflows/`.
- Helm is not used.
- Deployment and GitOps configurations are currently maintained for learning purposes.
