# Kubernetes Notes

## 1. Kubernetes Tools

### Devbox

Install Devbox:

```bash
curl -fsSL https://get.jetify.com/devbox | bash
```

Start the development environment:

```bash
devbox shell
```

Devbox can manage Kind and other development tools.

Documentation: https://jetify.com/devbox/docs/

### Kind

Kind runs local Kubernetes clusters using Docker containers.

Documentation: https://kind.sigs.k8s.io/docs/user/quick-start/

### Kubernetes Cluster Options

| Platform | Description | Cost |
|---|---|---|
| Kind | Local Kubernetes cluster | Free |
| Civo Kubernetes | Managed cloud Kubernetes | Paid |
| Google Kubernetes Engine (GKE) | Managed Google Cloud Kubernetes | Paid, subject to free-tier eligibility |

- Civo: https://www.civo.com/
- GKE: https://cloud.google.com/kubernetes-engine

## 2. Shell Aliases

Add these aliases to your shell configuration (e.g. `~/.zshrc`):

```bash
alias k='kubectl'
alias t='task'
alias tl='task --list-all'
```

## 3. Kubernetes Context

List and switch Kubernetes contexts:

```bash
kubectx
kubectl config current-context
kubectl config get-contexts
```

Always verify the current context before applying or deleting resources.

The current local Kind context is:

```bash
kubectl config use-context kind-dev-lab
```

## 4. Kubernetes Resource Commands

### Namespaces

```bash
kubectl get namespaces
kubectl get ns
```

### Workloads

```bash
kubectl get pods
kubectl get deployments
kubectl get rs
kubectl get jobs
kubectl get sts
```

### Networking

```bash
kubectl get services
kubectl get ingress
kubectl get gateway
```

### Configuration and Storage

```bash
kubectl get configmaps
kubectl get secrets
kubectl get pvc
kubectl get storageclasses
```

### Inspect resources

```bash
kubectl describe pod <pod-name>
kubectl get sts <statefulset-name> -o yaml | yq
kubectl get pods -A
```

Use `-n <namespace>` to inspect resources in a specific namespace.

## 5. Helm

Helm is a package manager for Kubernetes. It packages Kubernetes manifests into reusable charts and supports environment-specific values.

Common commands:

```bash
helm repo add <repo-name> <repo-url>
helm repo update
helm list -A
helm template user-service ./chart \
  --namespace devlab \
  -f helm-values-development.yaml
```

### Helm in User Service

The User Service Helm chart is maintained under:

```text
user-service/kubernetes/deployment/multi-environment/kluctl-gitops/user-service/
├── chart/
│   ├── Chart.yaml
│   ├── values.yaml
│   └── templates/
└── helm/
    ├── helm-chart.yaml
    ├── helm-values.yaml
    ├── helm-values-development.yaml
    └── helm-values-production.yaml
```

Environment-specific configuration:

| Values file | Environment |
|---|---|
| `helm-values-development.yaml` | Development |
| `helm-values-production.yaml` | Production |

The `helm-values.yaml` file selects the appropriate environment-specific values file.

Helm is managed through Kluctl in this deployment setup rather than being independently deployed with `helm upgrade --install`.

## 6. Port Forwarding

### Portainer

```bash
kubectl port-forward -n portainer svc/portainer 19000:9000 19443:9443
```

### User Service

Development:

```bash
kubectl port-forward -n devlab svc/user-service 8080:8080
```

Production:

```bash
kubectl port-forward -n devlab-prod svc/user-service 8082:8080
```

### PostgreSQL

```bash
kubectl port-forward -n devlab svc/postgres 5433:5432
```

Stop port-forwarding with `Ctrl + C`.

## 7. User Service Deployment Approaches

The User Service Kubernetes configurations are organized by deployment approach.

### Directory Structure

```text
user-service/
├── kubernetes/
│   ├── deployment/
│   │   ├── Taskfile.yml
│   │   ├── github-actions/
│   │   └── multi-environment/
│   │       └── kluctl-gitops/
│   │           ├── .kluctl.yaml
│   │           ├── deployment.yaml
│   │           ├── namespaces/
│   │           ├── clusters/
│   │           │   ├── all/
│   │           │   ├── dev/
│   │           │   └── prod/
│   │           └── user-service/
│   │               ├── .kluctl.yaml
│   │               ├── deployment.yaml
│   │               ├── chart/
│   │               └── helm/
│   └── <other-kubernetes-configurations>/
```

### Standard Kubernetes Manifests

Standard Kubernetes manifests are maintained separately and are used for local development with Tilt.

They include resources such as:

- Deployment
- Service
- IngressRoute
- ConfigMaps and Secrets

### Helm and Kluctl GitOps

The multi-environment deployment setup uses Helm and Kluctl together.

- **Helm:** Packages the User Service Kubernetes resources and manages environment-specific values.
- **Kluctl:** Renders and deploys the application configuration for each target.
- **Kluctl GitOps Controller:** Monitors the Git repository and reconciles Kubernetes resources based on Git configuration.

The outer GitOps targets are:

| Target | Cluster context | Purpose |
|---|---|---|
| `dev` | `kind-dev-lab` | Development GitOps configuration |
| `prod` | `kind-dev-lab` | Production-like GitOps configuration |

The application targets are:

| Target | Namespace | Spring profile |
|---|---|---|
| `development` | `devlab` | `dev` |
| `production` | `devlab-prod` | `prod` |

Both environments currently run in the same Kind cluster.

### CI/CD and Image Promotion

The main GitHub Actions workflow is:

`../../.github/workflows/user-service-ci.yml`

Development flow:

1. A push to `main` triggers CI.
2. The application is built and tested.
3. A Docker image is built, scanned and pushed using the commit SHA as its tag.
4. GitHub Actions updates the development Helm values file.
5. A Pull Request is created for the development image tag update.
6. After merging the PR, Kluctl GitOps reconciles the development environment.

Production flow:

1. Development testing is completed.
2. The `User Service CI` workflow is manually triggered using `workflow_dispatch`.
3. The 40-character SHA of the tested Docker image is provided as `image_tag`.
4. GitHub Actions updates the production Helm values file.
5. A production Pull Request is created.
6. After review and merge, Kluctl GitOps reconciles the production-like environment.

**Build Once, Deploy Many:** Both environments use the same Docker image SHA. Environment-specific settings, such as the Spring profile, namespace and configuration, are different.

The production-like environment currently shares the development PostgreSQL and Kafka services. It is not an isolated production infrastructure.

### Deployment Verification

Check pods:

```bash
kubectl get pods -n devlab
kubectl get pods -n devlab-prod
```

Check rollout status:

```bash
kubectl rollout status deployment/user-service -n devlab
kubectl rollout status deployment/user-service -n devlab-prod
```

Check application health:

```bash
curl http://localhost:8080/actuator/health
```

Check the running image SHA:

```bash
kubectl get deployment user-service -n devlab \
  -o jsonpath='{.spec.template.spec.containers[0].image}'
```

### Deployment Notes

- Tilt is used for local development.
- Standard Kubernetes manifests are maintained separately from the Helm chart.
- Helm and Kluctl are used for multi-environment deployment and GitOps learning.
- GitHub Actions handles CI, Docker image publishing and image tag update PRs.
- Production promotion reuses the image tested in development.
- GitHub Releases and Git tags are optional and are not required for the current commit SHA-based workflow.
- Always verify Kluctl reconciliation status, pod readiness, rollout status and application health after deployment.
- Avoid managing the same Kubernetes resources simultaneously with multiple deployment tools.