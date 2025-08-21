# 🏦 Sistema Bancario DevSu

Un sistema bancario simple construido con dos microservicios que trabajan juntos:

- **MS-Clients** (Puerto 8080): Maneja todo lo relacionado con clientes
- **MS-Accounts** (Puerto 8081): Se encarga de cuentas y transacciones

## 🏗️ Arquitectura

```
┌─────────────────┐    HTTP/Feign    ┌──────────────────┐
│   MS-Accounts   │ ───────────────→ │   MS-Clients     │
│   (Port 8081)   │                  │   (Port 8080)    │
│                 │ ←─────────────── │                  │
└─────────────────┘      Kafka       └──────────────────┘
         │                                    │
         ├─── PostgreSQL (ms_accounts_db)     ├─── PostgreSQL (ms_clients_db)
         ├─── Redis (Cache)                   └─── Kafka Consumer
         └─── Kafka Producer
```

## 🚀 Cómo empezar

### Lo que necesitas tener instalado

Solo necesitas **Docker** y **Docker Compose**. Si planeas desarrollar localmente también necesitarías **Java 17** y **Maven 3.9+**, pero para solo probar el sistema con Docker es suficiente.

### Levantar todo el sistema

```bash
# Desde el directorio del proyecto
docker-compose up --build

# O si prefieres que corra en segundo plano
docker-compose up --build -d
```

### Dale un par de minutos

El sistema se toma su tiempo para iniciar (unos 2-3 minutos) porque tiene que:
- Crear las bases de datos en PostgreSQL
- Levantar Kafka junto con Zookeeper  
- Compilar los microservicios
- Ejecutar las migraciones de base de datos

### Verificar que todo está funcionando

```bash
# Revisar la salud de ambos servicios
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health

# Ver qué está pasando en los logs
docker-compose logs -f
```

## 🛠️ Qué puedes hacer con cada servicio

### MS-Clients (http://localhost:8080)

Aquí manejas todo lo de clientes - crear, actualizar, consultar y eliminar. También puedes ver la documentación completa en `/swagger-ui.html`.

### MS-Accounts (http://localhost:8081) 

Este servicio se encarga de las cuentas bancarias y transacciones. Puedes crear cuentas, hacer depósitos/retiros, consultar movimientos y generar reportes. También tiene su documentación en `/swagger-ui.html`.

## 🧪 Probando los endpoints

### Colección de Postman

He preparado una colección completa de Postman con todos los endpoints listos para usar. Solo importa el archivo:

**📁 `DevSu-Banking-System.postman_collection.json`**

La colección incluye:
- Todos los endpoints de ambos microservicios
- Ejemplos de payloads para crear clientes, cuentas y transacciones
- Variables de entorno preconfiguradas
- Health checks para verificar el estado de los servicios

### Datos de prueba incluidos

El sistema viene con algunos datos de ejemplo que puedes usar para probar:
- **Clientes**: juan.perez, maria.gonzalez, carlos.rodriguez
- **Cuentas**: Un par de cuentas de ejemplo (ahorros y corriente)

### Reglas importantes

Cuando crees contraseñas para nuevos clientes, recuerda que deben tener:
- Al menos 8 caracteres
- Una mayúscula  
- Un número
- Un carácter especial

## 🔧 Comandos que te van a servir

### Manejando Docker Compose

```bash
# Ver qué está corriendo
docker-compose ps

# Pausar todo sin perder datos
docker-compose stop

# Reiniciar los servicios
docker-compose restart

# Empezar completamente desde cero (datos frescos)
docker-compose down
docker-compose up -d
```

### Algo importante sobre los datos

PostgreSQL no guarda datos entre reinicios. Cada vez que hagas `down/up` vas a tener los datos completamente frescos que vienen con Flyway. Esto está perfecto para desarrollo porque siempre sabes en qué estado están tus datos.

### Otros comandos útiles

```bash
# Ver logs en vivo
docker-compose logs -f

# Meterte a un contenedor si necesitas debuggear
docker-compose exec ms-clients bash
docker-compose exec postgres psql -U root -d ms_clients_db
```

### Si algo no funciona

```bash
# Revisar la base de datos directamente
docker-compose exec postgres psql -U root -d ms_clients_db

# Ver qué tiene Redis en cache
docker-compose exec redis redis-cli

# Verificar los mensajes de Kafka
docker-compose exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic client-account-count-events --from-beginning
```

## 🗄️ Qué hay en las bases de datos

### MS-Clients (ms_clients_db)
- **persons**: Info personal básica de las personas
- **clients**: Info específica del cliente (usuario, password, estado)

### MS-Accounts (ms_accounts_db)  
- **accounts**: Las cuentas bancarias con sus saldos
- **transactions**: Todos los movimientos de dinero

### 📄 Esquema completo
Puedes ver toda la estructura de las bases de datos en: **`database-schema.sql`**

⚠️ **Importante**: Este archivo es solo para revisión - no ejecutes los scripts manualmente porque ya se ejecutan automáticamente con Flyway.

## 🤝 Cómo se comunican los servicios

Los dos microservicios se hablan de un par de maneras:

### En tiempo real (HTTP)
- Cuando creas una cuenta, MS-Accounts le pregunta a MS-Clients si el cliente existe
- Uso Redis para cachear estas consultas por 5 minutos

### En segundo plano (Kafka)  
- Cada vez que pasa algo con una cuenta, MS-Accounts manda un mensaje
- MS-Clients escucha estos mensajes y actualiza el contador de cuentas activas

## ⚡ Stack técnico

Esto es lo que uso por debajo:
- Spring Boot 3.2.4 con Java 17
- PostgreSQL para guardar los datos
- Redis para cachear consultas
- Kafka para mensajes entre servicios
- Flyway para manejar cambios en la BD
- Docker para que todo corra sin problemas
- Swagger para documentar las APIs

## 🛠️ Si quieres desarrollar localmente

A veces es más cómodo correr los servicios directo en tu máquina:

```bash
# Levanta solo la infraestructura con Docker
docker-compose up postgres redis kafka zookeeper

# En otra terminal, corre cada microservicio
cd ms-clients && ./mvnw spring-boot:run
cd ms-accounts && ./mvnw spring-boot:run
```

## 📝 Algunas cosas que debes saber

### Puertos que usa el sistema
- **8080**: MS-Clients
- **8081**: MS-Accounts  
- **5432**: PostgreSQL
- **6379**: Redis
- **9092**: Kafka

### Credenciales por defecto
- **PostgreSQL**: usuario `root`, password `toor`
- **Redis y Kafka**: sin autenticación

## 🔧 Si algo sale mal

### Los servicios no arrancan
Revisa los logs para ver qué está pasando:
```bash
docker-compose logs ms-clients
docker-compose logs ms-accounts
```

### Kafka da problemas
A veces Kafka se pone caprichoso. Reinícialo:
```bash
docker-compose stop kafka zookeeper
docker-compose rm -f kafka zookeeper
docker-compose up kafka zookeeper
```

### La base de datos no se crea
Verifica que PostgreSQL esté funcionando:
```bash
docker-compose logs postgres
docker-compose exec postgres psql -U root -c "\l"
```

---

**¡Y listo!** 🎉 

Tienes todo funcionando. Usa la colección de Postman para probar los endpoints o visita las documentaciones en:
- http://localhost:8080/swagger-ui.html (MS-Clients)
- http://localhost:8081/swagger-ui.html (MS-Accounts)
