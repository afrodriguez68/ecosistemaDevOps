# Laboratorio Fundamentos de DevOps

## Información general

- **Universidad:** Universidad de La Sabana
- **Programa:** Maestría en Arquitectura de Software
- **Asignatura:** Fundamentos de DevOps
- **Estudiante:** Andres Rodriguez
- **Rol profesional:** Líder Técnico DevOps

---

## 1. Objetivo del laboratorio

Implementar un flujo **CI/CD en Kubernetes** con Jenkins configurado por JCasC, para:

1. Clonar un repositorio Git.
2. Compilar una aplicación Go.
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

Se creó un folder dedicado para SonarQube:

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

### 7.2 SonarQube Token

En SonarQube se generó un token de análisis para el proyecto y se usó en el pipeline.

> Recomendación: mover token a credencial Jenkins (secret text) y no dejarlo hardcodeado.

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
	 Ejecuta `sonar-scanner` contra `http://sonarqube-service:9000` y usa working dir temporal en `/tmp` para evitar errores de permisos (`.scannerwork`).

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

```md
![Pipeline exitoso](./evidencias/jenkins-pipeline-ok.png)
```

**Observaciones:**

- _________________________________________________
- _________________________________________________

### 10.2 Evidencia Docker Hub - Imagen publicada

**Qué evidenciar:** repositorio `afrodriguez68/example` con tags (`latest` y número de build).

```md
![Docker Hub tags](./evidencias/dockerhub-tags.png)
```

**Observaciones:**

- _________________________________________________
- _________________________________________________

### 10.3 Evidencia SonarQube - Resultado de análisis

**Qué evidenciar:** dashboard del proyecto (estado, issues, quality gate).

```md
![SonarQube resultado](./evidencias/sonarqube-analysis.png)
```

**Observaciones:**

- _________________________________________________
- _________________________________________________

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

## 12. Conclusión

Se logró implementar exitosamente un pipeline CI/CD sobre Kubernetes con Jenkins y JCasC, integrando compilación Go, análisis de calidad con SonarQube y publicación de imágenes en Docker Hub mediante Kaniko, resolviendo problemas típicos de entornos cloud-native (conectividad entre pods, permisos de workspace y ausencia de Docker daemon).

