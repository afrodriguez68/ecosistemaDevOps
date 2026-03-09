# ACTIVIDAD 1 - Entrega Tecnica CI/CD Completo

## 1. Informacion General
- Universidad: Universidad de La Sabana
- Programa: Maestria en Arquitectura de Software
- Asignatura: Fundamentos de DevOps
- Estudiante: Andres Rodriguez
- Rol profesional: Lider Tecnico DevOps
- Tipo: Individual
- Modalidad: Evaluativa
- Fecha: 2026-03-08

---

## 2. Objetivo del laboratorio
Implementar un pipeline CI/CD completo en Kubernetes, integrando seguridad automatizada y monitoreo en tiempo real, con el fin de mejorar trazabilidad, calidad, seguridad y operacion continua del software.

---

## 3. Alcance implementado

### 3.1 Pipeline CI/CD
- [x] CI con GitHub Actions en repositorio de aplicacion.
- [x] CD con Jenkins (JCasC + Job DSL) sobre Kubernetes.
- [x] Integracion de build, analisis de codigo, seguridad y publicacion de imagen Docker.

### 3.2 Seguridad
- [x] SonarQube para analisis estatico.
- [x] Snyk integrado al pipeline Jenkins (`snyk test` + `snyk monitor`).

### 3.3 Monitoreo
- [x] Prometheus desplegado en Kubernetes.
- [x] Grafana desplegado y conectado a Prometheus.
- [x] Exporters de cluster activos (`kube-state-metrics` y `node-exporter`).

### 3.4 Orquestacion y despliegue
- [x] Kubernetes como plataforma de ejecucion.
- [x] Jenkins, SonarQube, Prometheus y Grafana ejecutandose en namespace `laboratorios`.

---

## 4. Arquitectura de solucion

1. GitHub Actions ejecuta CI sobre el repositorio de aplicacion.
2. Jenkins en Kubernetes ejecuta CD mediante agente `CI` con contenedores por herramienta (`git`, `golang`, `sonarqube`, `snyk`, `kaniko`).
3. SonarQube realiza analisis estatico del codigo.
4. Snyk realiza analisis de dependencias Go y publica snapshot en portal Snyk.
5. Kaniko construye y publica imagen en Docker Hub.
6. Prometheus recolecta metricas de plataforma y Grafana las visualiza.

---

## 5. Flujo CI/CD implementado

### 5.1 CI (GitHub Actions)
- Trigger: `push` a `main` y `workflow_dispatch`.
- Etapas principales: checkout, build Go, analisis SonarQube, build/push de imagen.

### 5.2 CD (Jenkins)
Pipeline `ENTREGAUNISABANA/CI-CD-Pipeline` definido en:
- `jobs/jenkinsConfigJcasc/devops-jenkins-jobs/jenkinsConfig.groovy`

Etapas:
1. `Clone repository`
2. `Build with Go`
3. `Sonar analysis`
4. `Snyk analysis`
5. `Build and Push Docker image`

Publicacion Docker:
- `docker.io/afrodriguez68/example:${BUILD_NUMBER}`
- `docker.io/afrodriguez68/example:latest`

---

## 6. Seguridad integrada

### 6.1 SonarQube
- Host interno desde Jenkins: `http://sonarqube-service:9000`
- Se configuro `sonar.working.directory` en `/tmp` para evitar errores de permisos en pods efimeros.

### 6.2 Snyk
- Credencial Jenkins: `snyk-token` (Secret text).
- Comandos ejecutados en pipeline:
  - `snyk test --file=go.mod --package-manager=gomodules`
  - `snyk monitor --file=go.mod --package-manager=gomodules --project-name=devops-lab-micro --target-reference=laboratorio`
- Ajuste aplicado para `go.mod` con version `go 1.23.0` -> `go 1.23` durante ejecucion en pipeline.

---

## 7. Monitoreo activo

Manifiestos creados en:
- `k8s/monitoring/01_prometheus.yaml`
- `k8s/monitoring/02_grafana.yaml`
- `k8s/monitoring/03_monitoring_ingress.yaml`
- `k8s/monitoring/04_kube_state_metrics.yaml`
- `k8s/monitoring/05_node_exporter.yaml`

Componentes desplegados:
- Prometheus (`prometheus-service:9090`)
- Grafana (`grafana-service:3000`)
- kube-state-metrics
- node-exporter

Datasource Grafana:
- Nombre: `Prometheus`
- URL interna: `http://prometheus-service:9090`
- Provisionada via ConfigMap al arranque de Grafana.

---

## 8. Evidencias de funcionamiento

Imagenes disponibles en este repositorio:
- Jenkins pipeline exitoso: `imagejenkins.png`
- Publicacion Docker Hub: `imageDockerHub.png`
- SonarQube dashboard: `imageSonar.png`
- Webhook GitHub/Jenkins: `image-3.png`, `image-4.png`
- GitHub Actions: `image-2.png`

Adicionalmente, se validaron en consola:
- Prometheus y Grafana en estado `Running`.
- Datasource de Prometheus insertada en Grafana.
- Snyk test sin rutas vulnerables para el proyecto evaluado.

### 8.1 Espacios para capturas de evidencia


#### Evidencia CD - Jenkins Pipeline
![Evidencia CD](docs/evidencias/pipeline-cd/jenkins-pipeline.png)

#### Evidencia SonarQube
![Evidencia SonarQube](docs/evidencias/reportes-seguridad/sonarqube-dashboard.png)

#### Evidencia Snyk
![Evidencia Snyk](docs/evidencias/reportes-seguridad/snyk-report.png)

#### Evidencia Grafana (Monitoreo)
![Evidencia Grafana](docs/evidencias/dashboard-grafana/grafana-dashboard.png)



---

## 9. Retos enfrentados y soluciones aplicadas

1. `localhost` entre pods no funcionaba.
- Solucion: usar DNS de servicio interno (`sonarqube-service`).

2. Error de permisos en `.scannerwork`.
- Solucion: `-Dsonar.working.directory=/tmp/.scannerwork-${BUILD_NUMBER}`.

3. Docker daemon no disponible en agentes K8s.
- Solucion: reemplazo por Kaniko para build/push sin daemon.

4. Integracion Snyk en contenedor `snyk/snyk:docker`.
- Solucion: instalar Go en runtime y usar `gomodules`.

5. `go.mod` con formato `go 1.23.0` incompatible para `go list`.
- Solucion: normalizacion temporal en pipeline a formato `go 1.23`.

6. Recoleccion de metricas de cluster incompleta.
- Solucion: agregar `kube-state-metrics` y `node-exporter` + scrape configs en Prometheus.

---

## 10. Justificacion de herramientas

- GitHub Actions: CI nativo en repositorio, simple de mantener y auditable.
- Jenkins: mayor control de CD, agentes multi-contenedor y personalizacion via JCasC/Job DSL.
- SonarQube: visibilidad de deuda tecnica y calidad de codigo.
- Snyk: analisis de dependencias y monitoreo continuo de vulnerabilidades.
- Prometheus: estandar de facto para metricas en Kubernetes.
- Grafana: visualizacion y operacion basada en dashboards.
- Kubernetes: despliegue declarativo, aislamiento y escalabilidad.

---

## 11. Estructura final relevante del repositorio

```text
dockerImgs/
  jenkins/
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
  01_Namespace.yaml
  06_jenkinsJcascDeployment.yaml
  07_jenkinsJcascservice.yaml
  08_ingresRule.yaml
  sonarqube/
    01_sonarqube.yaml
    02_sonarqube_ingress.yaml
  monitoring/
    01_prometheus.yaml
    02_grafana.yaml
    03_monitoring_ingress.yaml
    04_kube_state_metrics.yaml
    05_node_exporter.yaml
README.md
README_ACTIVIDAD1_ENTREGA.md
```

---

## 12. Comandos de validacion rapida

```bash
kubectl get pods -n laboratorios
kubectl get svc -n laboratorios
kubectl get ingress -n laboratorios
```

```bash
kubectl logs -n laboratorios deploy/prometheus --tail=100
kubectl logs -n laboratorios deploy/grafana --tail=100
```

```bash
kubectl port-forward -n laboratorios svc/grafana-service 3000:3000
kubectl port-forward -n laboratorios svc/prometheus-service 9090:9090
```

---

## 13. Enlaces y accesos

- Repositorio GitHub (infra): `https://github.com/afrodriguez68/ecosistemaDevOps`
- Repositorio aplicacion ejemplo: `https://github.com/afrodriguez68/example`
- Jenkins (ingress local): `http://jenkins.local`
- SonarQube (ingress local): `http://sonarqube.local`
- Grafana (ingress local): `http://grafana.local`
- Prometheus (ingress local): `http://prometheus.local`

Nota: si no hay resolucion DNS local para esos hosts, usar `port-forward`.

---

## 14. Reflexion sobre eficiencia operativa

La implementacion logro automatizar de extremo a extremo la ruta commit->build->analisis->publicacion->observabilidad. El uso combinado de CI/CD, seguridad y monitoreo redujo tareas manuales, mejoro tiempos de retroalimentacion y aumento la trazabilidad tecnica de cambios y riesgos. En un entorno real, el siguiente paso es endurecer manejo de secretos (retirar tokens hardcoded) y agregar politicas de calidad/seguridad obligatorias para promotion entre ambientes.

---

## 15. Informacion de entrega

- Fecha de entrega: 2026-03-08
- Entregado por: Andres Rodriguez
- Tiempo invertido estimado: 8+ horas
- Observaciones:
  - Pipeline funcional en Jenkins con SonarQube, Snyk y Kaniko.
  - Monitoreo operativo con Prometheus + Grafana y metricas de cluster.
  - Evidencias graficas y manifiestos incluidos en el repositorio.
