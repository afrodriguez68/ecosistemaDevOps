# Laboratorio Fundamentos de DevOps

## Información general

- **Universidad:** Universidad de La Sabana
- **Programa:** Maestría en Arquitectura de Software
- **Asignatura:** Fundamentos de DevOps
- **Estudiante:** Andrés Rodríguez
- **Rol profesional:** Líder Técnico DevOps

---

## 1. Objetivo del laboratorio

Implementar un flujo **CI/CD en Kubernetes** con Jenkins configurado por JCasC, para:

1. Clonar un repositorio Git.
2. Compilar una aplicación Go (repositorio: https://github.com/afrodriguez68/example.git).
3. Ejecutar análisis estático con SonarQube.
4. Construir y publicar imagen en Docker Hub.

El objetivo final es contar con una base reproducible de automatización DevOps orientada a buenas prácticas de integración continua y entrega continua.

---

## 2. Arquitectura de la solución

### Componentes principales

- **Jenkins (JCasC)** desplegado en Kubernetes.
- **Agente CI en Kubernetes** con contenedores por herramienta:
	- `git`
	- `golang`
	- `sonarqube` (scanner CLI)
	- `kaniko` (build/push de imagen sin Docker daemon)
- **SonarQube Community** desplegado en Kubernetes (Deployment + Service + Ingress).
- **Docker Hub** como registry remoto de imágenes.

### Flujo de pipeline

1. `Clone repository`
2. `Build with Go`
3. `Sonar analysis`
4. `Build and Push Docker image`

---

## 3. Estructura relevante del repositorio

```text
dockerImgs/
	jenkins/
		dockerfile
		files/
			init.groovy
			plugins.txt
		jcasc/
			credentials.yaml
			general.yaml
			nodes.yaml
			seedJob.yaml

jobs/
	jenkinsConfigJcasc/
		devops-jenkins-jobs/
			jenkinsConfig.groovy

k8s/
	02_jenkinsJcascSecrets.yaml
	06_jenkinsJcascDeployment.yaml
	...
	sonarqube/
		01_sonarqube.yaml
		02_sonarqube_ingress.yaml
```

---

## 4. Prerrequisitos

Antes de ejecutar el laboratorio, validar:

- Kubernetes operativo (namespace de trabajo: `laboratorios`).
- `kubectl` configurado contra el clúster.
- Ingress Controller (Nginx) disponible.
- Jenkins con JCasC funcional.
- Cuenta Docker Hub con token **Read & Write**.
- SonarQube desplegado y accesible desde Jenkins.

---

## 5. Despliegue de Jenkins con JCasC

> Nota: este repositorio ya contiene los manifiestos y configuración. Esta sección documenta el procedimiento ejecutado.

### 5.1 Configuración JCasC

Se utilizaron archivos en `dockerImgs/jenkins/jcasc/` para definir:

- Seguridad base y librerías globales (`general.yaml`).
- Nodos/plantillas de agentes Kubernetes (`nodes.yaml`).
- Credenciales (`credentials.yaml`).
- Seed job (`seedJob.yaml`).

### 5.2 Agente `CI` para pipeline

La plantilla `CI` en `nodes.yaml` fue ajustada para incluir contenedores de:

- `git`
- `golang`
- `sonarqube` (`sonarsource/sonar-scanner-cli:latest`)
- `kaniko` (`gcr.io/kaniko-project/executor:debug`)

### 5.3 Despliegue Jenkins en Kubernetes

Aplicar manifiestos base del proyecto (según orden del repositorio):

```bash
kubectl apply -f k8s/
```

Y/o ejecutar el script de apoyo utilizado durante el laboratorio:

```bash
cd k8s
./jcasc.sh
```

---

## 6. Despliegue de SonarQube en Kubernetes

Se creó una carpeta dedicada para SonarQube:

- `k8s/sonarqube/01_sonarqube.yaml`
- `k8s/sonarqube/02_sonarqube_ingress.yaml`

### 6.1 Crear recursos

```bash
kubectl apply -f k8s/sonarqube/01_sonarqube.yaml
kubectl apply -f k8s/sonarqube/02_sonarqube_ingress.yaml
```

### 6.2 Validación

```bash
kubectl get pods -n laboratorios
kubectl get svc -n laboratorios
kubectl get ingress -n laboratorios
```

### 6.3 Acceso inicial

- Usuario: `admin`
- Password inicial: `admin`

En primer ingreso, SonarQube solicita cambio de contraseña.

---

## 7. Configuración de credenciales

### 7.1 Jenkins

Para publicar en Docker Hub se requiere credencial:

- **ID:** `dockerhub-creds`
- **Tipo:** Username with password
- **Username:** usuario Docker Hub
- **Password:** token Docker Hub con permisos **Read & Write**



---

## 8. Pipeline CI/CD implementado

El pipeline vive en:

- `jobs/jenkinsConfigJcasc/devops-jenkins-jobs/jenkinsConfig.groovy`

### 8.1 Etapas

1. **Clone repository**  
	 Clona la rama `main` del repositorio `https://github.com/afrodriguez68/example.git`.

2. **Build with Go**  
	 Ejecuta compilación con `go build ./...`.

3. **Sonar analysis**  
	 Ejecuta `sonar-scanner` contra `http://sonarqube-service:9000` y usa working dir temporal en `/tmp`.

4. **Build and Push Docker image**  
	 Construye y publica imagen con Kaniko en Docker Hub:
	 - `docker.io/afrodriguez68/example:${BUILD_NUMBER}`
	 - `docker.io/afrodriguez68/example:latest`

---

## 9. Lecciones aprendidas y ajustes técnicos

Durante la implementación se realizaron los siguientes ajustes de arquitectura:

1. **Snyk reemplazado por SonarQube** por restricciones de autenticación/licenciamiento.
2. **`localhost` no aplica entre pods**: se cambió a `http://sonarqube-service:9000`.
3. **Permisos `.scannerwork`**: se resolvió con `-Dsonar.working.directory=/tmp/.scannerwork-${BUILD_NUMBER}`.
4. **Docker daemon no disponible en agente K8s**: se reemplazó `docker build/push` por **Kaniko**.
5. **Error de push por scopes**: se resolvió con token Docker Hub con permisos correctos.

---

## 10. Evidencias (completar)

> Reemplazar cada bloque con capturas reales del laboratorio.

### 10.1 Evidencia Jenkins - Ejecución exitosa del pipeline

**Qué evidenciar:** vista de stages en verde + consola final del job.


![alt text](imagejenkins.png)

### 10.2 Evidencia Docker Hub - Imagen publicada

**Qué evidenciar:** repositorio `afrodriguez68/example` con tags (`latest` y número de build).


![alt text](imageDockerHub.png)

### 10.3 Evidencia SonarQube - Resultado de análisis

**Qué evidenciar:** dashboard del proyecto (estado, issues, quality gate).

![alt text](imageSonar.png)

---

## 11. Comandos de validación rápida

```bash
kubectl get pods -n laboratorios
kubectl get svc -n laboratorios
kubectl get ingress -n laboratorios
```

```bash
kubectl logs -n laboratorios deploy/sonarqube --tail=100
```

```bash
# En Jenkins: ejecutar job ENTREGAUNISABANA/CI-CD-Pipeline
# Verificar en Docker Hub que aparezcan los tags nuevos
```

---

## 12. Configuración de Webhook GitHub (ngrok)

Para disparar el pipeline automáticamente desde GitHub, se expuso Jenkins con ngrok y se configuró el endpoint estándar de Jenkins para webhooks.

### 12.1 Exponer Jenkins local

```bash
ngrok config add-authtoken <TU_AUTHTOKEN>
ngrok http 8080
```

Con esto, ngrok entrega una URL pública, por ejemplo:

`https://nonspecially-squshier-perry.ngrok-free.dev`

### 12.2 URL correcta del Payload en GitHub

En el repositorio GitHub (`Settings > Webhooks > Add webhook`), configurar:

- **Payload URL:** `https://nonspecially-squshier-perry.ngrok-free.dev/github-webhook/`
- **Content type:** `application/json`
- **Events:** `Just the push event`

> Importante: no usar la URL de login (`/login?...`) ni la URL del job. El endpoint correcto para GitHub plugin en Jenkins es `/github-webhook/`.

### 12.3 Validación del webhook

1. Realizar un `git push` al repositorio.
2. En GitHub revisar `Settings > Webhooks > Recent Deliveries`.
3. Confirmar respuesta HTTP `200`.
4. Verificar en Jenkins que se haya disparado el job `ENTREGAUNISABANA/CI-CD-Pipeline`.

### 12.4 Evidencia Webhook (completar)

**Qué evidenciar:** delivery exitoso (`200`) en GitHub y ejecución disparada en Jenkins.

![alt text](image-1.png)

---

## 13. Implementación equivalente con GitHub Actions (completar)

Como parte del laboratorio, también se implementó el flujo CI/CD equivalente usando **GitHub Actions**.

### 13.1 Objetivo

Documentar la alternativa a Jenkins para comparar enfoques de automatización CI/CD sobre el mismo proyecto.

### 13.2 Flujo implementado en GitHub Actions

El workflow fue implementado en el repositorio `example` con nombre **CI/CD** y trigger en:

- `push` sobre `main`
- `workflow_dispatch`

Estructura ejecutada del job `build-sonar-docker` (`runs-on: ubuntu-latest`):

1. **Checkout repository** (`actions/checkout@v4`).
2. **Set up Go** (`actions/setup-go@v5`, versión `1.23.x`, cache habilitado).
3. **Build with Go** (`go build ./...`).
4. **Sonar analysis** (`SonarSource/sonarqube-scan-action@v5`) con:
	- `SONAR_TOKEN` desde `secrets.SONAR_TOKEN`
	- `SONAR_HOST_URL` desde `secrets.SONAR_HOST_URL`
	- `-Dsonar.projectKey=example`
	- `-Dsonar.sources=.`
	- `-Dsonar.working.directory=/tmp/.scannerwork-${{ github.run_number }}`
5. **Set up Docker Buildx** (`docker/setup-buildx-action@v3`).
6. **Login to Docker Hub** (`docker/login-action@v3`) con:
	- `DOCKERHUB_USER`
	- `DOCKERHUB_TOKEN`
7. **Build and push Docker image** (`docker/build-push-action@v6`) con tags:
	- `docker.io/afrodriguez68/example:${{ github.run_number }}`
	- `docker.io/afrodriguez68/example:latest`

Comportamiento de tolerancia a fallos configurado en el workflow:

- `continue-on-error: true` en Sonar, login Docker y build/push.
- Mensajes `warning` explícitos para reportar error y continuar flujo.

### 13.3 Secretos requeridos en GitHub

En el repositorio `example`, sección `Settings > Secrets and variables > Actions`:

- `SONAR_TOKEN`
- `SONAR_HOST_URL`
- `DOCKERHUB_USER`
- `DOCKERHUB_TOKEN`

### 13.4 Workflow completo (anexo)

```yaml
name: CI/CD

on:
  push:
    branches: ["main"]
  workflow_dispatch:

permissions:
  contents: read

jobs:
  build-sonar-docker:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up Go
        uses: actions/setup-go@v5
        with:
          go-version: "1.23.x"
          cache: true

      - name: Build with Go
        run: go build ./...

      - name: Sonar analysis
        id: sonar_scan
        continue-on-error: true
        uses: SonarSource/sonarqube-scan-action@v5
        env:
          SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}
          SONAR_HOST_URL: ${{ secrets.SONAR_HOST_URL }}
        with:
          args: >
            -Dsonar.projectKey=example
            -Dsonar.sources=.
            -Dsonar.working.directory=/tmp/.scannerwork-${{ github.run_number }}

      - name: Report Sonar connection error and continue
        if: steps.sonar_scan.outcome == 'failure'
        run: |
          echo "::warning::Sonar analysis failed (possible connection/auth issue). Workflow continues."

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Login to Docker Hub
        id: docker_login
        continue-on-error: true
        uses: docker/login-action@v3
        with:
          username: ${{ secrets.DOCKERHUB_USER }}
          password: ${{ secrets.DOCKERHUB_TOKEN }}

      - name: Report Docker Hub login error and continue
        if: steps.docker_login.outcome == 'failure'
        run: |
          echo "::warning::Docker Hub login failed (possible connection/auth issue). Workflow continues."

      - name: Build and push Docker image
        id: docker_build_push
        continue-on-error: true
        uses: docker/build-push-action@v6
        with:
          context: .
          file: ./Dockerfile
          push: true
          tags: |
            docker.io/afrodriguez68/example:${{ github.run_number }}
            docker.io/afrodriguez68/example:latest

      - name: Report Docker push error and continue
        if: steps.docker_build_push.outcome == 'failure'
        run: |
          echo "::warning::Docker build/push failed (possible registry/network issue). Workflow continues."
```

### 13.5 Evidencias GitHub Actions (completar)

**Qué evidenciar:** ejecución exitosa del workflow, logs por job y publicación de artefactos/imágenes.

![alt text](imageGithubActions.png)

### 13.6 Evidencia adicional recomendada (completar)

**Qué evidenciar:** detalle de pasos Sonar y Docker con estado final del run.

![alt text](imageGithubActionsDetails.png)

### 13.7 Comparación breve Jenkins vs GitHub Actions (completar)

- **Jenkins:** _________________________________________________
- **GitHub Actions:** __________________________________________
- **Conclusión comparativa:** __________________________________

---

## 14. Conclusión

Se logró implementar exitosamente un pipeline CI/CD sobre Kubernetes con Jenkins y JCasC, integrando compilación Go, análisis de calidad con SonarQube y publicación de imágenes en Docker Hub mediante Kaniko, resolviendo problemas típicos de entornos cloud-native (conectividad entre pods, permisos de workspace y ausencia de Docker daemon).

