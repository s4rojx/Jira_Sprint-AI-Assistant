#!/usr/bin/env bash
set -euo pipefail

echo "=== Building application ==="
mvn clean package -DskipTests -B

IMAGE_TAG="${IMAGE_TAG:-local-$(git rev-parse --short HEAD)}"
echo "=== Building Docker image ${IMAGE_TAG} ==="
docker build --build-arg GIT_SHA="$(git rev-parse HEAD)" --build-arg BUILD_NUMBER="${IMAGE_TAG}" \
  -t "sprint-assistant:${IMAGE_TAG}" -t sprint-assistant:latest .

echo "=== Loading image into Minikube ==="
minikube image load "sprint-assistant:${IMAGE_TAG}"

echo "=== Applying Kubernetes manifests ==="
kubectl apply -f kubernetes/namespace.yaml
kubectl apply -f kubernetes/secret.yaml -n sprint-assistant
kubectl apply -f kubernetes/pvc.yaml -n sprint-assistant
kubectl apply -f kubernetes/deployment.yaml -n sprint-assistant
kubectl apply -f kubernetes/service.yaml -n sprint-assistant

echo "=== Pinning deployment to ${IMAGE_TAG} ==="
kubectl set image deployment/sprint-assistant \
  sprint-assistant="sprint-assistant:${IMAGE_TAG}" -n sprint-assistant

echo "=== Waiting for rollout ==="
kubectl rollout status deployment/sprint-assistant \
    -n sprint-assistant --timeout=5m

echo ""
echo "=== Done ==="
echo "URL: http://$(minikube ip):30080"
echo "Image: sprint-assistant:${IMAGE_TAG}"
