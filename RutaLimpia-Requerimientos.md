# RutaLimpia

## ¿Qué es RutaLimpia?

RutaLimpia es una aplicación para pedir el retiro de materiales reciclables desde el domicilio. El vecino registra qué material necesita retirar, cuántos kilos estima y en qué dirección y horario estará disponible. Después, un conductor puede consultar las paradas de su ruta y registrar el resultado del retiro.

## ¿Qué problema busca resolver?

La solicitud del vecino debe quedar registrada rápidamente y recibir un folio para poder consultarla. La asignación y coordinación del retiro se realizan después, para que el vecino no tenga que esperar a que se organice una ruta.

## ¿Qué pueden hacer los usuarios?

### Vecino

- Crear una cuenta e iniciar sesión.
- Crear una solicitud indicando dirección, tipo de residuo, cantidad y horario preferido.
- Recibir un folio y consultar el estado de sus solicitudes.

### Conductor

- Consultar las paradas de una ruta asignada.
- Registrar si un retiro se realizó o si falló.

## ¿Cómo está organizado el sistema?

La aplicación está separada en cuatro microservicios, cada uno responsable de una parte del trabajo:

- **Autenticación y usuarios:** registra usuarios, guarda sus contraseñas de forma segura y entrega tokens JWT al iniciar sesión.
- **Solicitudes:** recibe y consulta solicitudes de retiro, y mantiene sus estados e historial.
- **Flota:** administra los camiones y su disponibilidad.
- **Rutas:** organiza rutas y paradas. Se comunica con Solicitudes para actualizar el estado de una solicitud cuando se agrega una parada o se registra su resultado.

Cada microservicio tiene su propia base de datos MySQL. Las llamadas entre Rutas y Solicitudes se realizan mediante OpenFeign. Docker Compose permite iniciar los servicios y sus bases de datos para el desarrollo local.

## Seguridad

Los usuarios inician sesión con correo y contraseña. El sistema devuelve un token JWT que se envía en las solicitudes protegidas. Las acciones disponibles dependen del rol del usuario: `VECINO` o `CONDUCTOR`.

## Alcance pendiente

La propuesta inicial menciona Amazon API Gateway, SQS y Lambda para procesar asignaciones de forma asíncrona. Esos componentes deben considerarse pendientes hasta que se incorporen y prueben; el flujo actual entre Rutas y Solicitudes utiliza OpenFeign.
