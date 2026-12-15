# Kubernetes Notes

## 1. Kubernetes Tools

### Devbox

Install Devbox:

```bash
curl -fsSL https://get.jetify.com/devbox | bash
```

Start development environment:

```bash
devbox shell
```

Kind and other development tools can be managed through Devbox.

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

Helm is a package manager for Kubernetes.

Common commands:

```bash
helm repo add <repo-name> <repo-url>
helm repo update
helm list -A
helm upgrade --install <release-name> <chart-name> \
  --namespace <namespace> \
  --create-namespace
```

### Portainer Helm installation

```bash
helm repo add portainer https://portainer.github.io/k8s/
helm repo update

helm upgrade --install portainer portainer/portainer \
  --namespace portainer \
  --create-namespace \
  -f kubernetes/portainer/values.yaml
```

## 6. Port Forwarding

Portainer:

```bash
kubectl port-forward -n portainer svc/portainer 19000:9000 19443:9443
```

User Service:

```bash
kubectl port-forward -n devlab svc/user-service 8080:8080
```

PostgreSQL:

```bash
kubectl port-forward -n devlab svc/postgres 5433:5432
```

Stop port-forwarding with `Ctrl + C`.


## 7. User Service Deployment Approaches

The User Service Kubernetes configurations are organized into separate directories based on their deployment approach.

### Directory Structure

```text
kubernetes/
├── README.md
│
├── user-service/
│   ├── deployment.yml
│   ├── service.yml
│   └── ingressroute.yml
│
├── user-service-helm/
│   ├── Chart.yaml
│   ├── values.yaml
│   ├── values-development.yaml
│   └── templates/
│
└── deployment/
    ├── README.md
    ├── Taskfile.yml
    ├── github-actions/
    │   └── Taskfile.yml
    └── kluctl-gitops/
        ├── .kluctl.yaml
        ├── deployment.yaml
        ├── Taskfile.yml
        ├── namespaces/
        └── clusters/
```

### Standard Kubernetes Manifests

The `user-service/` directory contains standard Kubernetes YAML manifests:

- Deployment
- Service
- IngressRoute

These manifests are currently used for local development with Tilt.

### Helm Chart

The `user-service-helm/` directory contains a Helm Chart for managing User Service deployments across multiple environments.

Environment-specific configuration is maintained using separate values files.

| Values file | Environment |
|---|---|
| `values.yaml` | Default configuration |
| `values-development.yaml` | Development |

Additional environment configurations, such as staging and production, can be added when needed.

Common Helm commands:

```bash
helm lint ./user-service-helm

helm template user-service ./user-service-helm \
  -n devlab \
  -f ./user-service-helm/values-development.yaml

helm upgrade --install user-service ./user-service-helm \
  -n devlab \
  --create-namespace \
  -f ./user-service-helm/values-development.yaml
```

### Deployment and GitOps

The `deployment/` directory contains CI/CD and GitOps learning examples.

- `Taskfile.yml`: Main Taskfile that includes other Taskfiles.
- `github-actions/`: Helper tasks for generating version tags and updating image tags in Kubernetes manifests.
- `kluctl-gitops/`: GitOps configuration using Kluctl.

The main GitHub Actions CI workflow remains in:

`.github/workflows/user-service-ci.yml`

### Deployment Notes

- Tilt is currently used for local development.
- Standard Kubernetes manifests and Helm Chart are maintained separately.
- Helm is intended for learning multi-environment deployments.
- Kluctl is intended for learning GitOps workflows.
- Helm and Kluctl configurations are not currently part of the active deployment workflow.
- Avoid managing the same Kubernetes resources simultaneously with multiple deployment tools.
