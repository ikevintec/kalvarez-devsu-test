# MS-Accounts

Este es el microservicio que maneja las cuentas bancarias y transacciones. Está construido con Spring Boot y sigue una arquitectura limpia.

## Qué hace

- **Cuentas**: Crear, ver, actualizar y eliminar cuentas bancarias
- **Transacciones**: Registrar movimientos de dinero (ingresos y egresos)
- **Tipos de cuenta**: Maneja cuentas de ahorros y corriente
- **Saldos**: Los saldos se actualizan automáticamente con cada transacción
- **Validación de clientes**: Se conecta con MS-Clients para verificar que los clientes existen
- **Cache con Redis**: Guarda las consultas de clientes por 5 minutos para no estar preguntando siempre
- **Eventos**: Manda mensajes a Kafka cuando pasa algo con las cuentas
- **Reportes**: Genera estados de cuenta por cliente y rango de fechas

## Como está organizado

Sigue arquitectura hexagonal con estas capas:

- **Dominio**: Las entidades principales (Account, Transaction)
- **Aplicación**: La lógica de negocio (Services, Ports)  
- **Adaptadores**: Las interfaces externas (Controllers, Repositories)

### Componentes principales

- **Entidades**: `Account`, `Transaction`
- **Eventos**: `AccountEvent`, `ClientAccountCountEvent` 
- **Servicios**: `AccountService`, `TransactionService`, `ReportService`
- **Controladores**: `AccountController`, `TransactionController`, `ReportController`
- **Repositorios**: `AccountRepository`, `TransactionRepository`
- **Integraciones**: `ClientValidationAdapter` (cliente Feign con cache Redis)
- **Publicador de eventos**: `KafkaEventPublisher`

## Correr las pruebas

Para ejecutar los tests:

```shell
./mvnw test
```

Incluye pruebas unitarias, de integración y usa Testcontainers para probar con bases de datos reales.

