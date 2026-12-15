# Kubernetes Deployment

This directory contains Kubernetes deployment configurations and CI/CD automation for the User Service.

The deployment setup uses **Helm, Kluctl, GitHub Actions and Task** to demonstrate multi-environment Kubernetes deployments and GitOps workflows.

## Directory Structure

```text
deployment/
├── Taskfile.yml
├── github-actions/
│   └── Taskfile.yml
└── multi-environment/
    └── kluctl-gitops/
        ├── .kluctl.yaml
        ├── deployment.yaml
        ├── Taskfile.yml
        ├── namespaces/
        ├── clusters/
        │   ├── all/
        │   ├── dev/
        │   └── prod/
        └── user-service/
            ├── .kluctl.yaml
            ├── deployment.yaml
            ├── chart/
            │   ├── Chart.yaml
            │   ├── values.yaml
            │   └── templates/
            └── helm/
                ├── helm-chart.yaml
                ├── helm-values.yaml
                ├── helm-values-development.yaml
                ├── helm-values-production.yaml
                └── kustomization.yaml
```

## Environments

Development and production-like environments are deployed into separate namespaces in the same local Kind cluster.

| Setting | Development | Production |
|---|---|---|
| Kluctl target | `development` | `production` |
| Namespace | `devlab` | `devlab-prod` |
| Spring profile | `dev` | `prod` |
| Docker image tag | Commit SHA | Same commit SHA |
| PostgreSQL | Development database | Shared development database |
| Kafka | Development Kafka | Shared development Kafka |

The production environment is currently a learning environment, not a separate production cluster. It uses the development PostgreSQL and Kafka services while running with the `prod` Spring profile.

## GitHub Actions CI/CD

The main workflow is located at:

`../../../.github/workflows/user-service-ci.yml`

The workflow handles application validation, Docker image creation and image tag updates.

### Development deployment flow

1. A commit is pushed to `main`.
2. GitHub Actions builds and tests the application.
3. Docker image is built, scanned and pushed to Docker Hub using the commit SHA as its image tag.
4. The `update-tags` job updates `helm-values-development.yaml`.
5. A Pull Request is created to update the development image tag.
6. After the PR is merged, Kluctl GitOps reconciles the development configuration.
7. The development deployment is verified before production promotion.

### Production promotion flow

Production promotion is triggered manually through GitHub Actions using `workflow_dispatch`.

1. Open the `User Service CI` workflow in GitHub Actions.
2. Select **Run workflow**.
3. Provide the 40-character commit SHA of the Docker image tested in development.
4. The `promote-production` job validates the SHA.
5. The production Helm values file is updated with the same image SHA.
6. A production Pull Request is created.
7. Review and merge the PR.
8. Kluctl GitOps reconciles the production configuration.

**Important:** Development and production use the same Docker image. Only environment-specific configuration, such as the Spring profile, differs.

This follows the **Build Once, Deploy Many** approach.

## Task Commands

Run commands from the repository root.

### GitHub Actions helpers

Generate a version tag from Git history:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml github-actions:generate-version-tag
```

Update the development image tag:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml github-actions:update-image-tag NEW_TAG=<commit-sha>
```

Update the production image tag:

```bash
task -t user-service/kubernetes/deployment/Taskfile.yml github-actions:update-production-image-tag NEW_TAG=<commit-sha>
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

## Deployment Verification

Check development pods:

```bash
kubectl get pods -n devlab
```

Check production pods:

```bash
kubectl get pods -n devlab-prod
```

Check deployment rollout:

```bash
kubectl rollout status deployment/user-service -n devlab
kubectl rollout status deployment/user-service -n devlab-prod
```

Check application health:

```bash
kubectl port-forward -n devlab svc/user-service 8080:8080
curl http://localhost:8080/actuator/health
```

Check the deployed image:

```bash
kubectl get deployment user-service -n devlab \
  -o jsonpath='{.spec.template.spec.containers[0].image}'
```

## Technologies

- Kubernetes
- Kind
- Helm
- Kluctl
- Kluctl GitOps Controller
- GitHub Actions
- Docker
- Task
- Spring Boot Actuator

## Notes

- The local Kind cluster is used for development and production-like deployment experiments.
- Helm manages the User Service Kubernetes resources through Kluctl.
- Kluctl manages environment-specific deployments and GitOps reconciliation.
- GitHub Actions uses commit SHA-based Docker image tags.
- Production promotion reuses the image already tested in development.
- GitHub Releases and Git tags are not required for the current SHA-based promotion workflow.
- GitOps reconciliation should be verified through KluctlDeployment status and Kubernetes workload health.
- Avoid managing the same Kubernetes resources simultaneously with multiple deployment tools.