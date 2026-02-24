kind create cluster --config 00_00_Cluster.yaml
kubectl apply -f 01_Namespace.yaml
kubectl apply -f 00_02_ServiceAccountAndToken.yaml -n laboratorios
kubectl create rolebinding jenkins-admin-binding1 --clusterrole=admin --serviceaccount=laboratorios:jenkins-slave -n laboratorios
kubectl apply -f 02_jenkinsJcascSecrets.yaml --namespace=laboratorios
kubectl apply -f 03_jenkinsJcascPersistenceVolumeClaim.yaml --namespace=laboratorios
kubectl apply -f 04_jenkinsJcascPersistenceVolume.yaml --namespace=laboratorios
kubectl create configmap jenkinsjcasc-configmap --from-file=$PWD/jenkins.yaml -n laboratorios
kind load docker-image jenkins-jcasc:1.0 --name "laboratorios"
kubectl apply -f 06_jenkinsJcascDeployment.yaml --namespace=laboratorios
kubectl apply -f 07_jenkinsJcascservice.yaml --namespace=laboratorios
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml
kubectl wait --namespace ingress-nginx \
    --for=condition=ready pod \
    --selector=app.kubernetes.io/component=controller \
    --timeout=90s
kubectl apply -f 08_ingresRule.yaml --namespace=laboratorios
kubectl describe secret $(kubectl describe serviceaccount jenkins -n laboratorios | grep Token | awk '{print $2}') -n laboratorios
