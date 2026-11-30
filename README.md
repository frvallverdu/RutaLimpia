# RutaLimpia

**Integrantes:** Francisco Vallverdú y Diego Ramos

## ¿Qué es RutaLimpia?

RutaLimpia permite que un vecino solicite el retiro de materiales reciclables desde su domicilio. La solicitud queda registrada con un folio y un estado. Después, un conductor puede agregarla a una ruta y registrar si el retiro se realizó o falló.

## Arquitectura y servicios

| Servicio | Puerto | Responsabilidad |
| --- | ---: | --- |
| API Gateway de la aplicación (`gateway-ms`) | 8080 | Enruta las peticiones a los microservicios. |
| Autenticación y usuarios | 8086 | Registra vecinos, inicia sesión y entrega tokens JWT. |
| Solicitudes | 8084 | Registra solicitudes, tipos de residuo e historial de estado. Publica el evento de creación en SQS cuando está habilitado. |
| Flota | 8085 | Registra camiones y consulta su disponibilidad. |
| Rutas | 8087 | Administra rutas y paradas; se comunica con Solicitudes mediante OpenFeign. |
| MySQL | 3307–3310 en el host | Cada microservicio usa su propia base de datos. |

El proyecto utiliza dos componentes llamados gateway: `gateway-ms` es el gateway Spring que se ejecuta con los contenedores; Amazon API Gateway es la entrada HTTP pública usada en AWS.

## Requisitos

- Git.
- Docker Desktop y Docker Engine en ejecución.
- Postman para las pruebas HTTP.
- Para enviar a SQS desde AWS: una instancia EC2 con un perfil de instancia que permita `sqs:SendMessage` a la cola.

Las imágenes compilan los microservicios con Java 21 y Maven durante el build de Docker. No hace falta instalar Java ni Maven en el computador para iniciar el sistema con Compose.

## Clonar el repositorio

En PowerShell, Terminal o Git Bash:

```bash
git clone https://github.com/frvallverdu/RutaLimpia.git
cd RutaLimpia
```

## Configurar `.env`

Compose necesita las variables de las cuatro bases MySQL, sus usuarios y la clave compartida de JWT. El `.env` va en la raíz, junto a `docker-compose.yml`, y no se debe subir a Git.

Ejemplo para un entorno local desechable:

```dotenv
MYSQL_ROOT_PASSWORD=RootLocal123!

AUTH_DB_USER=AUTH_app
AUTH_DB_PASSWORD=AuthLocal123!

SOLICITUDES_DB_USER=SOLICITUDES_app
SOLICITUDES_DB_PASSWORD=SolicitudesLocal123!

FLOTA_DB_USER=FLOTA_app
FLOTA_DB_PASSWORD=FlotaLocal123!

RUTAS_DB_USER=RUTAS_app
RUTAS_DB_PASSWORD=RutasLocal123!

JWT_SECRET=PEGA_AQUI_UNA_CLAVE_BASE64_ALEATORIA_DE_32_BYTES

AWS_REGION=us-east-1
AWS_SQS_ENABLED=false
SOLICITUDES_QUEUE_URL=
```

Genera una clave JWT de 32 bytes en vez de usar la frase de ejemplo:

```bash
openssl rand -base64 32
```

En PowerShell:

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Copia el resultado en `JWT_SECRET`. Debe ser el mismo valor para Autenticación, Solicitudes y Rutas, porque esos servicios validan tokens. Las contraseñas anteriores son solo valores de ejemplo local; usa valores propios y mantenlos fuera del repositorio.

### Bases de datos y volúmenes

En una instalación limpia, las imágenes MySQL crean la base de datos y el usuario indicados por las variables al inicializar el volumen. Cambiar las variables en `.env` después de crear el volumen **no cambia automáticamente** la contraseña del usuario MySQL que ya existe. Si un entorno persistente tiene credenciales antiguas, hay que actualizar ese usuario en MySQL; no publiques contraseñas reales.

Compose conserva los datos en volúmenes nombrados. `docker compose down` detiene y elimina los contenedores, pero conserva los datos. `docker compose down -v` también elimina los volúmenes y todos los datos de las bases.

## Iniciar y revisar el sistema local

Desde la raíz del repositorio:

```bash
docker compose up --build -d
docker compose ps
```

El primer build puede tardar mientras Docker descarga imágenes y Maven resuelve dependencias. Para ver los últimos registros:

```bash
docker compose logs --tail=100
```

Para seguir los registros de un servicio en tiempo real:

```bash
docker compose logs -f --tail=100 solicitudes-ms
```

Para detener el sistema conservando las bases de datos:

```bash
docker compose down
```

No uses `docker compose down -v` salvo que quieras borrar los datos de desarrollo.

## Probar localmente con Postman

Los ejemplos usan el gateway local `http://localhost:8080`. La cuenta de ejemplo debe registrarse una sola vez por base de datos.

### 1. Registrar un vecino

`POST http://localhost:8080/api/usuarios/vecinos`

Header: `Content-Type: application/json`

Body → raw → JSON:

```json
{
  "nombre": "Vecino",
  "apellido": "Prueba",
  "rut": "22222222-2",
  "email": "vecino.demo@example.com",
  "telefono": "912345678",
  "contrasena": "ClaveDemo123"
}
```

La respuesta `201 Created` entrega el ID del vecino y el rol `VECINO`. Si el correo o el RUT ya existe, usa la cuenta existente o elige valores únicos. La contraseña de registro debe tener entre 8 y 72 caracteres.

### 2. Iniciar sesión y obtener JWT

`POST http://localhost:8080/api/auth/login`

```json
{
  "email": "vecino.demo@example.com",
  "contrasena": "ClaveDemo123"
}
```

La respuesta `200 OK` incluye `token` y `tipo: "Bearer"`. En las solicitudes protegidas, Postman → Authorization → Bearer Token: pega solo el valor de `token`. No publiques el token ni lo guardes en el repositorio. Los JWT tienen una duración limitada; si expira, inicia sesión de nuevo.

### 3. Consultar tipos de residuo

`GET http://localhost:8080/api/solicitudes/tipos-residuo`

Usa el token Bearer de un vecino. La respuesta contiene los IDs disponibles; selecciona uno de esa respuesta para crear la solicitud. En el entorno probado, por ejemplo, Plástico tiene ID `2`.

### 4. Crear y consultar una solicitud

`POST http://localhost:8080/api/solicitudes`

Usa el mismo token Bearer y un `tipoResiduoId` obtenido en el paso anterior:

```json
{
  "vecinoId": "ID_DEVUELTO_AL_REGISTRAR_EL_VECINO",
  "direccion": "Av. Ejemplo 123",
  "tipoResiduoId": 2,
  "horarioPreferido": "2026-12-01T10:00:00",
  "cantidadKg": 5
}
```

`horarioPreferido` usa el formato `AAAA-MM-DDTHH:mm:ss`; `cantidadKg` debe ser un entero positivo. La respuesta `201 Created` incluye el folio y el estado inicial `PENDIENTE`.

Para consultar las solicitudes del vecino:

`GET http://localhost:8080/api/solicitudes/vecino/ID_DEL_VECINO`

Esta operación también requiere un token de un usuario con rol `VECINO`.

### 5. Probar Flota y Rutas

Consulta camiones y su disponibilidad:

```text
GET http://localhost:8080/api/camiones
GET http://localhost:8080/api/camiones/disponibles
```

Consulta rutas existentes:

```text
GET http://localhost:8080/api/rutas
```

Para agregar una solicitud como parada, debe existir una ruta, el folio debe pertenecer a una solicitud `PENDIENTE` y el token debe corresponder a un conductor:

`POST http://localhost:8080/api/rutas/{idRuta}/paradas`

```json
{
  "folio": "PEGA_AQUI_EL_FOLIO",
  "direccion": "Av. Ejemplo 123",
  "orden": 1
}
```

Rutas usa OpenFeign para pedir a Solicitudes que cambie el estado a `ASIGNADA`. El resultado se registra con:

`PATCH http://localhost:8080/api/rutas/{idRuta}/paradas/{idParada}/resultado`

```json
{
  "estado": "EXITOSO",
  "observacion": "Retiro realizado"
}
```

También se acepta `FALLIDO`; en ese caso indica el motivo en `observacion`. Rutas comunica el resultado a Solicitudes, que cambia el estado a `REALIZADA` o `FALLIDA`.

## Integración AWS: API Gateway, SQS y Lambda

En AWS, la API HTTP pública de API Gateway es la entrada externa. Su URL de invocación actual es:

```text
https://0x2qxuwkdf.execute-api.us-east-1.amazonaws.com
```

La etapa es `$default`, por lo que no se agrega `/prod` al endpoint. Las rutas usadas en la prueba son:

| Método | Ruta |
| --- | --- |
| POST | `/api/auth/login` |
| POST | `/api/usuarios/vecinos` |
| GET | `/api/solicitudes/tipos-residuo` |
| POST | `/api/solicitudes` |

Las rutas GET y POST usan una integración HTTP con método `ANY`, para que API Gateway reenvíe al backend el método que recibió. El API HTTP reenvía las rutas `/api/...` al gateway de la aplicación en EC2. Si la IP pública de EC2 cambia, el destino de la integración debe actualizarse. El backend valida los JWT y los roles requeridos.

### Variables AWS en la EC2

En el `.env` privado de la EC2 configura:

```dotenv
AWS_REGION=us-east-1
AWS_SQS_ENABLED=true
SOLICITUDES_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/590184112726/rutalimpia-solicitudes
```

El `.env` real no debe subirse a Git. El contenedor de Solicitudes usa el SDK de AWS para Java y la cadena predeterminada de credenciales; en EC2 debe usar un perfil de instancia con permiso `sqs:SendMessage` para la cola. No guardes claves AWS en el código ni en el repositorio.

Si se ejecuta en un equipo local, deja `AWS_SQS_ENABLED=false` salvo que se haya configurado de forma segura una identidad AWS de desarrollo.

### Desplegar manualmente en EC2

Después de que los cambios estén integrados en `main`, desde la instancia:

```bash
cd ~/RutaLimpia
git pull origin main
docker compose up -d --build solicitudes-ms
docker compose ps solicitudes-ms
docker compose logs --since=5m --tail=100 solicitudes-ms
```

Para iniciar todos los servicios del proyecto:

```bash
docker compose up -d
docker compose ps
```

El despliegue se realiza manualmente en EC2; no se incluye un pipeline CI/CD.

### Enviar una solicitud desde Postman

1. Inicia sesión por API Gateway con `POST /api/auth/login` y copia el `token` de la respuesta.
2. Consulta `GET /api/solicitudes/tipos-residuo` con Authorization → Bearer Token.
3. Crea la solicitud con `POST /api/solicitudes`, el mismo token y un tipo de residuo existente.

URL completa del POST:

```text
https://0x2qxuwkdf.execute-api.us-east-1.amazonaws.com/api/solicitudes
```

Ejemplo de Body → raw → JSON:

```json
{
  "vecinoId": "3",
  "direccion": "Dirección de prueba SQS",
  "tipoResiduoId": 2,
  "horarioPreferido": "2026-12-01T10:00:00",
  "cantidadKg": 5
}
```

Usa el ID del vecino que devolvió el registro y el ID de tipo de residuo que devuelve la consulta. La respuesta esperada es `201 Created`, con el folio y el estado `PENDIENTE`.

### Mensaje de SQS y comprobación en Lambda

Con `AWS_SQS_ENABLED=true`, el publicador genera un JSON con `evento`, `folio`, `vecinoId`, `direccion`, `tipoResiduo`, `cantidadKg`, `horarioPreferido`, `estado` y `pruebaId`. SQS lo entrega a la función Lambda `laboratorio-receptor` mediante su disparador.

Un mensaje de ejemplo (los valores cambian en cada solicitud):

```json
{
  "evento": "SOLICITUD_CREADA",
  "folio": "FOLIO_GENERADO",
  "vecinoId": "3",
  "direccion": "Dirección de prueba SQS",
  "tipoResiduo": "Plástico",
  "cantidadKg": 5,
  "horarioPreferido": "2026-12-01T10:00",
  "estado": "PENDIENTE",
  "pruebaId": "UUID_GENERADO"
}
```

El log del microservicio muestra el folio, `pruebaId` y `messageId` de SQS:

```bash
docker compose logs --since=5m solicitudes-ms | grep 'Evento SOLICITUD_CREADA enviado a SQS'
```

En AWS, abre CloudWatch → Registros → grupo `/aws/lambda/laboratorio-receptor` → flujo más reciente. Lambda imprime `MENSAJE_RECIBIDO` junto con el `messageId`, `pruebaId`, `evento` y `folio`. Que la cola muestre cero mensajes disponibles puede ser normal: Lambda los consume rápidamente. Para comprobar el recorrido, compara los mismos identificadores entre el log de Solicitudes y el de Lambda.

El evento de SQS que recibe la función tiene este formato externo; `body` es el JSON anterior serializado como texto:

```json
{
  "Records": [
    {
      "messageId": "MESSAGE_ID_DEVUELTO_POR_SQS",
      "body": "{\"evento\":\"SOLICITUD_CREADA\",\"folio\":\"FOLIO_GENERADO\",\"vecinoId\":\"3\",\"direccion\":\"Dirección de prueba SQS\",\"tipoResiduo\":\"Plástico\",\"cantidadKg\":5,\"horarioPreferido\":\"2026-12-01T10:00\",\"estado\":\"PENDIENTE\",\"pruebaId\":\"UUID_GENERADO\"}"
    }
  ]
}
```

Ejemplo del manejador Python usado por la Lambda:

```python
import json

def lambda_handler(event, context):
    for record in event["Records"]:
        body = json.loads(record["body"])
        entry = {
            "accion": "MENSAJE_RECIBIDO",
            "messageId": record["messageId"],
            "pruebaId": body["pruebaId"],
            "evento": body["evento"],
            "folio": body["folio"],
        }
        print(json.dumps(entry), flush=True)
```

La evidencia de extremo a extremo consiste en que el folio, `pruebaId` y `messageId` coincidan entre el log del microservicio y el registro de CloudWatch.

## Swagger / OpenAPI

Con Docker Compose en ejecución, abre Swagger UI:

| Microservicio | URL |
| --- | --- |
| Autenticación y usuarios | http://localhost:8086/swagger-ui/index.html |
| Solicitudes | http://localhost:8084/swagger-ui/index.html |
| Flota | http://localhost:8085/swagger-ui/index.html |
| Rutas | http://localhost:8087/swagger-ui/index.html |

La especificación JSON está en `/v3/api-docs` del puerto correspondiente. En Swagger, usa **Authorize** y pega solo el token, sin escribir `Bearer`. Crear y consultar solicitudes requiere rol `VECINO`; asignar una solicitud o registrar su resultado requiere rol `CONDUCTOR`. El registro público crea vecinos; no permite elegir el rol conductor.
