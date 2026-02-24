# Ecosistema DevOps - Kubernetes Local

Configuración completa para un clúster de Kubernetes ligero en tu PC local usando minikube.

## 🚀 Inicio Rápido

### Instalación Automática
```bash
# Clonar el repositorio
git clone <repository-url>
cd ecosistemaDevOps

# Ejecutar script de configuración automática
chmod +x scripts/setup.sh
./scripts/setup.sh
```

### Gestión del Clúster
```bash
# Iniciar clúster
./scripts/start-cluster.sh

# Pausar clúster (para ahorrar recursos)
./scripts/stop-cluster.sh pause

# Detener clúster completamente
./scripts/stop-cluster.sh stop

# Resetear clúster
./scripts/reset-cluster.sh

# Monitorear clúster
./scripts/monitor-cluster.sh
```

## 📁 Estructura del Proyecto

```
ecosistemaDevOps/
├── README.md                     # Este archivo
├── kubernetes-setup-guide.md     # Guía detallada de instalación
├── kubernetes-cheatsheet.md      # Comandos útiles de kubectl
├── scripts/                      # Scripts de automatización
│   ├── setup.sh                 # Configuración inicial automática
│   ├── start-cluster.sh         # Iniciar clúster
│   ├── stop-cluster.sh          # Detener/pausar clúster
│   ├── reset-cluster.sh         # Reiniciar clúster desde cero
│   └── monitor-cluster.sh       # Monitoreo en tiempo real
└── manifests/                   # Manifiestos de Kubernetes
    ├── examples/                # Ejemplos básicos
    │   ├── nginx-deployment.yaml
    │   ├── nginx-service.yaml
    │   ├── configmap-example.yaml
    │   └── secret-example.yaml
    └── monitoring/              # Configuración de monitoreo
        ├── resource-monitor.yaml
        └── README.md
```

## 🎯 Características

- **Configuración optimizada** para recursos limitados (2GB RAM, 2 CPUs)
- **Scripts automatizados** para instalación y gestión
- **Ejemplos listos para usar** de deployments, services, configmaps y secrets
- **Monitoreo básico** del clúster incluido
- **Documentación completa** con comandos útiles

## 🔧 Requisitos del Sistema

- **RAM**: 2GB libres (recomendado 4GB)
- **CPU**: 2 núcleos
- **Espacio en disco**: 5GB libres
- **Sistema Operativo**: Windows 10/11
- **Docker**: Desktop instalado y ejecutándose

## 📚 Documentación

- [📖 Guía de Instalación Completa](kubernetes-setup-guide.md)
- [⚡ Cheat Sheet de Comandos](kubernetes-cheatsheet.md)
- [📊 Configuración de Monitoreo](manifests/monitoring/README.md)
- [🎯 Ejemplos de Manifiestos](manifests/README.md)

## 🚀 Primeros Pasos Después de la Instalación

1. **Verificar el clúster**:
   ```bash
   kubectl cluster-info
   kubectl get nodes
   ```

2. **Probar un deployment de ejemplo**:
   ```bash
   kubectl apply -f manifests/examples/nginx-deployment.yaml
   kubectl apply -f manifests/examples/nginx-service.yaml
   ```

3. **Acceder al servicio**:
   ```bash
   minikube service nginx-service
   ```

4. **Ver el dashboard** (opcional):
   ```bash
   minikube dashboard
   ```

## 💡 Consejos para Optimizar Recursos

- **Pausa el clúster** cuando no lo uses: `./scripts/stop-cluster.sh pause`
- **Usa el monitoreo** para ver el consumo: `./scripts/monitor-cluster.sh`
- **Limita los recursos** de tus deployments (ver ejemplos en `manifests/`)
- **Usa imágenes ligeras** como `alpine` cuando sea posible

## 🆘 Solución de Problemas

### El clúster no inicia
```bash
# Verificar Docker
docker info

# Verificar minikube
minikube status
minikube logs

# Resetear si es necesario
./scripts/reset-cluster.sh
```

### Recursos insuficientes
```bash
# Reducir recursos asignados
minikube config set memory 1024
minikube config set cpus 1
minikube delete
minikube start
```

### Comandos útiles para debugging
```bash
kubectl get events --sort-by=.metadata.creationTimestamp
kubectl describe pod <pod-name>
kubectl logs <pod-name>
```

## 🤝 Contribuir

¡Las contribuciones son bienvenidas! Por favor:

1. Fork el repositorio
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📝 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

## 🔗 Enlaces Útiles

- [Documentación oficial de Kubernetes](https://kubernetes.io/docs/)
- [Documentación de minikube](https://minikube.sigs.k8s.io/docs/)
- [kubectl Cheat Sheet oficial](https://kubernetes.io/docs/reference/kubectl/cheatsheet/)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)

---

⭐ Si este proyecto te ha sido útil, ¡dale una estrella!
