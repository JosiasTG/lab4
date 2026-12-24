# BankX – transactions-service

Microservicio reactivo del laboratorio 4-1: movimientos de cuenta con WebFlux, MongoDB reactivo, reglas de riesgo en H2/JPA y stream SSE.

## Requisitos

- JDK 17
- Maven 3.9+
- MongoDB en `localhost:27017`

## Arranque

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
mvn spring-boot:run
```

La API queda en `http://localhost:8084`.

Consola H2: `http://localhost:8082`  
JDBC URL: `jdbc:h2:mem:testdb`  
Usuario: `sa`  
Password: vacío

La consola no queda en el puerto `8084` porque WebFlux usa Netty y la consola H2 de Spring es servlet. Por eso se levanta el servidor web propio de H2 en `8082`.

## Endpoints

- `POST /api/transactions`
- `GET /api/transactions?accountNumber=001-0001`
- `GET /api/stream/transactions`

## Pruebas rápidas

Crear transacción OK:

```http
POST http://localhost:8084/api/transactions
Content-Type: application/json

{
  "accountNumber": "001-0001",
  "type": "DEBIT",
  "amount": 100
}
```

Rechazo por riesgo:

```json
{
  "accountNumber": "001-0001",
  "type": "DEBIT",
  "amount": 2000
}
```

Rechazo por fondos insuficientes:

```json
{
  "accountNumber": "001-0002",
  "type": "DEBIT",
  "amount": 900
}
```

Listar movimientos:

```http
GET http://localhost:8084/api/transactions?accountNumber=001-0001
```

Stream SSE:

```http
GET http://localhost:8084/api/stream/transactions
```

La colección de Postman está en `postman/BankX-Transactions-Service.postman_collection.json`.

## Tests

```powershell
mvn test
```

Los tests usan la base Mongo `bankx-test` y no levantan la consola H2, así pueden correr aunque la aplicación esté arriba en `8084`.
