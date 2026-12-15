# Portainer

## Kubernetes Installation

Portainer is installed in the local Kind cluster using Helm.

### Check resources

```bash
kubectl get pods,svc -n portainer
```

### Access Portainer

Start port forwarding:

```bash
kubectl port-forward -n portainer svc/portainer 19000:9000 19443:9443
```

Access:

- HTTP: http://localhost:19000
- HTTPS: https://localhost:19443

Complete the initial administrator setup through the web interface.

### Logs

```bash
kubectl logs deployment/portainer -n portainer
```

## Docker Swarm (Legacy Learning Notes)

These commands are for a separate Docker Swarm installation, not the current Kubernetes-based Portainer installation.

### Deploy Portainer Agent Stack

```bash
docker stack deploy -c portainer-agent-stack.yml portainer
```

### List services

```bash
docker stack services portainer
```

### Force service update

```bash
docker service update --force portainer_portainer
```

### Inspect logs

```bash
docker logs $(docker ps -q --filter name=portainer_portainer) 2>&1 | grep -i setup
```

Do not store administrator passwords in documentation or Git.