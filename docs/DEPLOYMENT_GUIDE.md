# Sprintmate deployment guide

## Local

Keep Jira credentials in the repository-root `.env` (never in Git). The supported keys are documented in `.env.example`.

```powershell
docker build --build-arg GIT_SHA=$(git rev-parse --short HEAD) --build-arg BUILD_NUMBER=local -t sprintmate:local .
docker run --rm --name sprintmate-local -p 8080:8080 --env-file .env sprintmate:local
```

The image runs as UID/GID 1001, stores H2 snapshots under `/app/data`, and exposes `/actuator/health` for Docker health checks.

## Kubernetes

`kubernetes/secret.yaml` is a template and must not contain real credentials. Create the namespace, Secret, PVC, Deployment, and NodePort service through Jenkins or with the commands documented in the repository deployment workflow. The PVC is required because H2 snapshots are file-backed.

## Jenkins

1. Install Jenkins plugins: Pipeline, Git, Credentials Binding, JUnit, Docker Pipeline, and Kubernetes CLI support.
2. Add a Jenkins “Username with password” credential with ID `sprintmate-jira`. Use the Jira account email as the username and the Jira API token as the password. Never paste the token into the Jenkinsfile or repository.
3. Create a Pipeline job pointed at the repository and select “Pipeline script from SCM”. Use the repository `Jenkinsfile`.
4. Ensure the agent has Java 21+, Maven, Node/npm, Docker, `kubectl`, Minikube, and Trivy on `PATH`, and that the Jenkins service account can access Docker and the Kubernetes context.
5. Run once with `DEPLOY_TO_K8S=false`. This validates checkout, tests, frontend build, JAR, Docker build, and scans without requiring the cluster.
6. Configure the Jira URL/project/board parameters, then run with `DEPLOY_TO_K8S=true`. The deploy stage creates the Kubernetes Secret from the protected credential, rolls out the Deployment, waits for readiness, and runs health/SPA smoke tests.

The pipeline validates tool versions, publishes JUnit reports, archives build artifacts, and uses a 30-minute timeout plus concurrency protection. Jira credentials are available only inside the deployment binding and are masked by Jenkins.
