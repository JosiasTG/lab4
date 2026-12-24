# BankX – transactions-service

Microservicio reactivo del laboratorio 4: movimientos de cuenta con WebFlux, MongoDB reactivo, reglas de riesgo en H2/JPA, stream SSE, Log4j2 JSON, Resilience4j y controles de calidad (Jacoco, Checkstyle, SonarQube).

## Requisitos

- JDK 17
- Maven 3.9+
- MongoDB en `localhost:27017`
- Docker (SonarQube)
- Postman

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

## Laboratorio 4-2

### Logs JSON + correlation id

Log4j2 escribe JSON en consola. Cada request acepta o genera `X-Correlation-Id` y lo devuelve en la respuesta. El valor queda en MDC como `corrId`.

### Riesgo remoto con Resilience4j

`TransactionService` consulta `RiskRemoteClient`, que llama a `GET /mock/risk/allow` con Circuit Breaker, Retry y TimeLimiter.

- Mock: débito mayor a `1200` se rechaza.
- Si el remoto falla, hay timeout o el circuito abre, el fallback usa el `RiskService` legado en H2 (`boundedElastic`).
- Para forzar fallback: `bankx.risk.fail=true` en `application.yaml`.

Config relevante:

- `bankx.risk.base-url=http://localhost:8084`
- `bankx.risk.fail=false`
- `bankx.risk.delay-ms=200`
- Actuator: `/actuator/health` y `/actuator/metrics`

### Calidad

```powershell
mvn clean verify
```

- Jacoco: `target/site/jacoco/index.html` y `target/site/jacoco/jacoco.xml`. Umbral por clase: 70% líneas y 60% branches.
- Checkstyle: `google_checks.xml`, falla el `verify` si hay violaciones.

SonarQube:

```powershell
docker run -d --name sonar -p 9000:9000 sonarqube:lts-community
```

Web: `http://localhost:9000` (`admin` / `admin`). Luego:

```powershell
mvn -DskipTests=false `
    -Dsonar.projectKey=bankx-transactions `
    -Dsonar.projectName="BankX Transactions Service" `
    -Dsonar.host.url=http://localhost:9000 `
    -Dsonar.login=TU_TOKEN `
    -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml `
    clean verify sonar:sonar
```

## Endpoints

- `POST /api/transactions`
- `GET /api/transactions?accountNumber=001-0001`
- `GET /api/stream/transactions`
- `GET /mock/risk/allow?currency=PEN&type=DEBIT&amount=100`
- `GET /actuator/health`

## Pruebas rápidas

Crear transacción OK:

```http
POST http://localhost:8084/api/transactions
Content-Type: application/json
X-Correlation-Id: bootcamp-demo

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

La colección de Postman está en `postman/BankX-Transactions-Service.postman_collection.json`. Incluye los casos OK/error, el header `X-Correlation-Id`, el mock de riesgo y actuator.

## Tests

```powershell
mvn test
```

Los tests usan la base Mongo `bankx-test` y no levantan la consola H2, así pueden correr aunque la aplicación esté arriba en `8084`.
