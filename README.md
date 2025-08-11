### Java Spring template project

This project is based on a GitLab [Project Template](https://docs.gitlab.com/ee/gitlab-basics/create-project.html).

Improvements can be proposed in the [original project](https://gitlab.com/gitlab-org/project-templates/spring).

### CI/CD with Auto DevOps

This template is compatible with [Auto DevOps](https://docs.gitlab.com/ee/topics/autodevops/).

If Auto DevOps is not already enabled for this project, you can [turn it on](https://docs.gitlab.com/ee/topics/autodevops/#enabling-auto-devops) in the project settings.

### Spring Boot all-in-one backend reference application
- Spring Framework
    - Spring data JPA
    - Spring data MongoDB
    - Spring Web
        - controller
        - controller advice
        - problem+json
        - declarative RestClient
    - Spring kafka
    - Spring security
    - Spring Scheduler
    - Spring Retry
- Helm
- Kustomize
- DevOps pipeline
- Terraform AKS

### run


```
gradle generateAvro
gradle bootRun
```
- http://localhost:8080/jpa/shares
- http://localhost:8080/mongo/shares
- http://localhost:8080/kafka/shares
- http://localhost:8080/api/assets/stockPrices/AAPL

## GITLAB CI kubernetes deploy to public cluster

- Store k8s credentials as protected variables
- create kubeconfig file
-

```
kubectl config view --minify --flatten > kubeconfig.yaml
base64 kubeconfig.yaml
```

## GITLAB FLUX CD kubernetes deploy to public cluster
- a Gradle Kotlin build (Kotlin + Spring Boot)
- a Dockerfile
- a Kustomize structure (base + overlay)
- and a GitLab CI pipeline that builds & pushes the container image and updates a GitOps repository (the repo Flux watches)
- This pattern is the common GitLab → build image → push to registry → commit updated kustomize overlay → Flux picks up change flow.
- CI will kustomize edit set image (or edit kustomization.yaml) in the overlay to set newName and newTag. Flux will apply overlay/production path to the cluster.
- On the cluster, Flux must be configured to watch the GITOPS_REPO and path kustomize/overlays/production.

I'll keep placeholders and a few small notes where you must set secrets/variables.


## GITLAB CI kubernetes deploy to private cluster
- The flux bootstrap gitlab command deploys the Flux controllers on a Kubernetes cluster and configures the controllers to sync the cluster state from a GitLab project.
- Export your GITLAB PAT
- Read [Run the bootstrap for a project on your personal GitLab account](https://fluxcd.io/flux/installation/bootstrap/gitlab/)
- Read [Get started connecting a Kubernetes cluster to GitLab](https://docs.gitlab.com/user/clusters/agent/getting_started/)
- Read [Building a Full GitOps Pipeline with GitLab CI and FluxCD](https://medium.com/@fenari.kostem/from-code-to-kubernetes-building-a-full-gitops-pipeline-with-gitlab-ci-and-fluxcd-aa6188ca517f)
```
export GITLAB_TOKEN=<gl-token>
flux bootstrap gitlab --deploy-token-auth --owner=robertrong --repository=kotlinspring --branch=master --path=clusters/my-cluster  --personal
```

## Gradle Kustomize deploy
- kustomize edit set image myregistry.com/myproject=myregistry.com/myproject:<git-tag> -> inside deploy/, which updates the images: section in kustomization.yaml.
- This means deployment.yaml doesn’t need to be changed manually — it can still have :latest as a placeholder.
- Then kubectl apply -k deploy applies the version-updated manifest.
### Overlay structure
- Gives you a Kustomize overlay structure so you can have dev, staging, and prod deployments with shared base configs.
- That would make your Gradle task target different environments with -Penv=dev or -Penv=prod.

To deploy on dev:
```
./gradlew kustomizeDeploy --args=kustomize/overlays/dev
or
./gradlew kustomizeDeploy -Penv=dev

kubectl apply -k kustomize/overlays/dev
```
To deploy on prod:
```
./gradlew kustomizeDeploy --args=kustomize/overlays/prod
or
./gradlew kustomizeDeploy -Penv=prod

kubectl apply -k kustomize/overlays/prod
```



