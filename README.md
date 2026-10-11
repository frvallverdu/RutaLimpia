# RutaLimpia

<<<<<<< HEAD
**Integrantes:** Francisco Vallverdú y Diego Ramos

## ¿Qué es RutaLimpia?

RutaLimpia permite que un vecino solicite el retiro de materiales reciclables desde su domicilio. La solicitud queda registrada con un folio y un estado. Después, un conductor puede agregarla a una ruta y registrar si el retiro se realizó o falló.

## Funciones principales

- Los vecinos se registran, inician sesión y reciben un token JWT.
- Los vecinos crean solicitudes y consultan sus retiros.
- Los conductores consultan las rutas y paradas asignadas y registran el resultado del retiro.
- Flota permite registrar camiones y consultar cuáles están disponibles.
- Rutas se comunica con Solicitudes usando OpenFeign para actualizar los estados de una solicitud al agregar una parada o registrar su resultado.

## Microservicios

| Microservicio | Puerto local | Responsabilidad |
| --- | ---: | --- |
| Autenticación y usuarios | 8086 | Registro de vecinos, inicio de sesión y perfil |
| Solicitudes | 8084 | Solicitudes, tipos de residuo e historial de estado |
| Flota | 8085 | Registro y disponibilidad de camiones |
| Rutas | 8087 | Rutas y paradas |

Cada microservicio utiliza su propia base de datos MySQL. Docker Compose inicia los servicios y las bases de datos para el entorno local.

## Requisitos para ejecutar

- Git.
- Docker Desktop, abierto y con Docker Engine en ejecución.
- Postman para probar los endpoints.

Al ejecutar Docker Compose, las imágenes de los microservicios descargan las dependencias Maven y compilan el código con Java 21. No hace falta instalar Java ni Maven en el computador para seguir estos pasos.

## Clonar el repositorio

En PowerShell, Terminal o Git Bash:

    git clone https://github.com/frvallverdu/RutaLimpia.git
    cd RutaLimpia

## Configurar variables locales

El archivo .env no se sube al repositorio. Créalo en la carpeta raíz del proyecto, junto a docker-compose.yml, y agrega valores de desarrollo local:

    MYSQL_ROOT_PASSWORD=RutaLimpia123!
    JWT_SECRET=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=

Estos valores son solo para una demostración local. No uses esta clave JWT en producción. Si cambias las variables, utiliza la misma JWT_SECRET en los servicios que validan tokens.

## Construir e iniciar el sistema

Desde la raíz del repositorio, ejecuta:

    docker compose up --build -d

La primera ejecución puede tardar porque Docker descarga las imágenes, resuelve las dependencias Maven y construye los cuatro microservicios. Comprueba que los contenedores estén activos:

    docker compose ps

Para ver los registros de todos los servicios:

    docker compose logs -f

Para ver los registros de un servicio específico:

    docker compose logs -f autenticacion-ms

## Probar con Postman

Usa las direcciones y endpoints de abajo. Para las operaciones protegidas, selecciona Authorization → Bearer Token y pega el token obtenido al iniciar sesión. No escribas Bearer dentro del campo: Postman lo agrega.

### 1. Registrar un vecino e iniciar sesión

Registra un vecino:

    POST http://localhost:8086/api/usuarios/vecinos
    Content-Type: application/json

    {
      "nombre": "Vecino",
      "apellido": "Prueba",
      "rut": "22222222-2",
      "email": "vecino.demo@example.com",
      "telefono": "912345678",
      "contrasena": "ClaveDemo123"
    }

Inicia sesión para recibir el token:

    POST http://localhost:8086/api/auth/login
    Content-Type: application/json

    {
      "email": "vecino.demo@example.com",
      "contrasena": "ClaveDemo123"
    }

Prueba el perfil con el token:

    GET http://localhost:8086/api/usuarios/perfil

### 2. Crear y consultar una solicitud

Con el token de vecino, lista los tipos de residuo:

    GET http://localhost:8084/api/solicitudes/tipos-residuo

Crea una solicitud usando un tipoResiduoId que exista en la respuesta:

    POST http://localhost:8084/api/solicitudes
    Content-Type: application/json

    {
      "vecinoId": "vecino.demo@example.com",
      "direccion": "Av. Ejemplo 123",
      "tipoResiduoId": 1,
      "horarioPreferido": "2026-10-12T10:00:00",
      "cantidadKg": 5
    }

La respuesta incluye el folio y el estado inicial PENDIENTE. Guarda el folio para las pruebas siguientes. Para consultar las solicitudes del vecino:

    GET http://localhost:8084/api/solicitudes/vecino/vecino.demo@example.com

### 3. Probar Flota

Consulta los camiones y los disponibles:

    GET http://localhost:8085/api/camiones
    GET http://localhost:8085/api/camiones/disponibles

Flota también permite registrar, actualizar y eliminar camiones mediante los endpoints definidos en CamionController.

### 4. Probar Rutas y la comunicación con Solicitudes

Consulta las rutas existentes:

    GET http://localhost:8087/api/rutas

Para probar la integración completa, debe existir una cuenta con rol CONDUCTOR. El endpoint público de registro crea vecinos; no permite que un usuario elija el rol conductor. Una vez obtenidos un token de conductor, un idRuta y el folio de una solicitud PENDIENTE, agrega la solicitud como parada:

    POST http://localhost:8087/api/rutas/{idRuta}/paradas
    Content-Type: application/json

    {
      "folio": "PEGA_AQUI_EL_FOLIO",
      "direccion": "Av. Ejemplo 123",
      "orden": 1
    }

Esta operación usa OpenFeign para pedir a Solicitudes que cambie la solicitud a ASIGNADA. Luego se puede registrar el resultado de la parada:

    PATCH http://localhost:8087/api/rutas/{idRuta}/paradas/{idParada}/resultado
    Content-Type: application/json

    {
      "estado": "EXITOSO",
      "observacion": "Retiro realizado"
    }

También se acepta FALLIDO; en ese caso se debe indicar el motivo en observacion. Rutas comunica el resultado a Solicitudes, que cambia el estado a REALIZADA o FALLIDA.

## Detener el sistema

Para detener los contenedores conservando los datos de las bases:

    docker compose down

Para borrar también los volúmenes y los datos locales:

    docker compose down -v

Advertencia: docker compose down -v elimina los datos guardados en las bases de datos locales.

## Componentes pendientes de la arquitectura propuesta

La arquitectura inicial también propone Amazon API Gateway, SQS y Lambda. Esos componentes no forman parte del despliegue local descrito aquí mientras no estén implementados. En la configuración local actual, los microservicios se publican en los puertos indicados y la comunicación entre Rutas y Solicitudes se realiza mediante OpenFeign.

## Swagger / OpenAPI

Cada microservicio tiene una página Swagger UI propia. Con los contenedores en ejecución, abre:

| Microservicio | Swagger UI |
| --- | --- |
| Autenticación y usuarios | http://localhost:8086/swagger-ui/index.html |
| Solicitudes | http://localhost:8084/swagger-ui/index.html |
| Flota | http://localhost:8085/swagger-ui/index.html |
| Rutas | http://localhost:8087/swagger-ui/index.html |

La especificación OpenAPI en formato JSON está disponible en /v3/api-docs en el puerto correspondiente.

En Autenticación, el registro de vecino y el inicio de sesión son públicos. Para probar el perfil y las operaciones protegidas de Solicitudes o las operaciones de Rutas que llaman a Solicitudes, inicia sesión, copia el token JWT y pulsa **Authorize** en Swagger UI. Pega solo el token, sin escribir Bearer; Swagger agrega ese prefijo automáticamente. Solicitudes valida el rol: crear y consultar solicitudes requiere VECINO; asignar una solicitud o registrar su resultado requiere CONDUCTOR. Flota no exige token en la configuración actual.
=======
Integrantes : Francisco Vallverdú ; Diego Ramos
https://chatgpt.com/s/cx_6ac7e53ee6808191871233ba9653d4d6
>>>>>>> origin/main
