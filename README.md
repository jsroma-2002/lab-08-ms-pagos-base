# ms-pagos (proyecto base)

Código parcial del taller ConfigMaps + HashiCorp Vault + Arquitectura Hexagonal.
El proyecto compila y arranca. Faltan 5 TODO; mientras tanto, los endpoints responden 500 o 501 e indican qué falta.

| TODO | Archivo |
|---|---|
| 1a | config/application.yml |
| 1b | k8s/configmap.yaml |
| 2 | infrastructure/adapter/out/configmap/ParametrosConfigMapAdapter.java |
| 3 | domain/model/Credencial.java |
| 4 | application/service/PagoService.java |
| 5a y 5b | infrastructure/adapter/out/vault/VaultSecretosAdapter.java |

`mvn test` empieza con 9 pruebas en rojo de 16. Los TODO 2 a 5 están terminados cuando las 16 pasan. El TODO 1 se comprueba con el servicio arrancado.

## Requisitos

Java 17, Maven 3.8+, Docker y Postman (o curl).

**Antes de la sesión**, con internet, deja descargado lo que se usa en el taller:

```
mvn -B test-compile
docker compose pull
```

## Levantar Vault y crear el secreto

```
docker compose up -d
docker exec vault vault kv put secret/pagos/ms-pagos api-key=demo-9f3a7c21
```

Vault corre en modo dev: guarda todo en memoria. Si reinicias el contenedor, vuelve a crear el secreto.

## Arrancar el servicio

Ejecuta estos comandos en la raíz del proyecto, porque Spring Boot lee `./config/application.yml` desde el directorio donde arranca.

PowerShell:

```
$env:VAULT_TOKEN = "root"
mvn spring-boot:run
```

Bash:

```
export VAULT_TOKEN=root
mvn spring-boot:run
```

En el IDE, agrega `VAULT_TOKEN=root` a las variables de entorno de la ejecución y usa la raíz del proyecto como directorio de trabajo.

## Endpoints

| Método | Ruta | Origen del dato |
|---|---|---|
| GET | /api/pagos/parametros | ConfigMap |
| GET | /api/pagos/credencial | Vault (sale enmascarada) |
| POST | /api/pagos/validar | Regla de negocio con los parámetros del ConfigMap |

La colección de Postman está en `postman/`.

## Reto opcional: desplegar en Kubernetes

Primero termina todos los TODO: la imagen no se construye si alguna prueba falla. Luego, con Kubernetes activo en Docker Desktop y Vault levantado con docker compose.

1. Crear la política y un token que solo puede leer este secreto. El comando imprime el token:

```
docker exec vault vault policy write ms-pagos /politicas/ms-pagos-policy.hcl
docker exec vault vault token create -policy=ms-pagos -ttl=8h -field=token
```

2. Construir la imagen y desplegar, reemplazando `<token>` por el valor anterior:

```
docker build -t ms-pagos:1.0.0 .
kubectl create secret generic ms-pagos-vault --from-literal=token=<token>
kubectl apply -f k8s/
kubectl rollout status deployment/ms-pagos
kubectl port-forward service/ms-pagos 8081:8080
```

3. `GET http://localhost:8081/api/pagos/parametros` responde ambiente `dev` y monto máximo `5000`: misma aplicación, otra configuración.

4. Cambia `monto-maximo` en `k8s/configmap.yaml`, aplica de nuevo y reinicia los pods, porque la aplicación lee la configuración al arrancar. Al terminar, abre otra vez el port-forward:

```
kubectl apply -f k8s/configmap.yaml
kubectl rollout restart deployment/ms-pagos
```

Si usas minikube o kind, carga la imagen en el clúster y cambia `host.docker.internal` por la dirección de tu equipo vista desde el clúster.

## Solo para laboratorio

Vault en modo dev, el token `root` y HTTP sin TLS no se usan en producción.
