# MS-Clients

Microservicio para manejar clientes construido con Spring Boot.

## Qué hace

- **Clientes**: Crear, ver, actualizar y eliminar clientes
- **Personas**: Maneja información personal asociada a cada cliente
- **Autenticación**: Valida credenciales de usuario y contraseña
- **Contador de cuentas**: Lleva control de cuántas cuentas activas tiene cada cliente
- **Eventos**: Escucha mensajes de Kafka para actualizar contadores
- **Validación**: Verifica que las contraseñas cumplan con los requisitos de seguridad

## Como está organizado

Sigue arquitectura hexagonal con estas capas:

- **Dominio**: Las entidades principales (Client, Person)
- **Aplicación**: La lógica de negocio (Services, Ports)  
- **Adaptadores**: Las interfaces externas (Controllers, Repositories)

### Componentes principales

- **Entidades**: `Client`, `Person`
- **Servicios**: `ClientService`
- **Controladores**: `ClientController`
- **Repositorios**: `ClientRepository`, `PersonRepository`
- **Eventos**: `ClientAccountEventListener` (escucha eventos de Kafka)

## Correr las pruebas

Para ejecutar los tests:

```shell
./mvnw test
```

Incluye pruebas unitarias, de integración y usa Testcontainers para probar con bases de datos reales.

## 📝 Recomendación

Para probar los endpoints de manera más fácil y organizada, usa la colección de Postman incluida en el proyecto: **`DevSu-Banking-System.postman_collection.json`**
