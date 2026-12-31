# Banreservas — Exchange Rate Offer Comparator

Solución en **Java 21 + Quarkus** con **Arquitectura Hexagonal** que consulta en paralelo múltiples APIs de tipo de cambio (JSON y XML), tolera fallos parciales y devuelve la mejor oferta (el mayor monto convertido) en el menor tiempo posible.

## Arquitectura y estructura

El repositorio está dividido en dos microservicios independientes:

```text
banreservas-exchange/
├── docker-compose.yml
├── Banreservas_Exchange_Rate_Comparator.postman_collection.json
├── exchange-rate-comparator/   # Servicio principal (puerto 8080)
└── mock-exchange-apis/         # Simulador de las 3 APIs externas (puerto 8081)
```

* **`exchange-rate-comparator/` (`8080`):** Implementa arquitectura hexagonal (`domain`, `application`, `infrastructure`), llamadas concurrentes con **Mutiny** (`Uni.combine()`), timeouts con **SmallRye Fault Tolerance** y seguridad **Basic Auth + RBAC**.
* **`mock-exchange-apis/` (`8081`):** Simula los 3 contratos externos definidos en la prueba:
  * **API1 (JSON):** `{from, to, value}` → `{rate}` (se multiplica por el monto).
  * **API2 (XML):** `<XML><From/><To/><Amount/></XML>` → `<XML><Result/></XML>` (monto ya convertido).
  * **API3 (JSON anidado):** `{exchange: {sourceCurrency, targetCurrency, quantity}}` → `{statusCode, message, data: {total}}` (monto ya convertido).

## Prerrequisitos

* **Java 21** (JDK) y **Maven** (o usar el `./mvnw` incluido en cada proyecto).
* **Docker** y **Docker Compose**.

## Cómo ejecutar con Docker Compose

### 1. Compilar ambos proyectos

Desde la raíz del repositorio (`banreservas-exchange/`), empaqueta los dos microservicios para generar los artefactos JVM que utilizan los `Dockerfile.jvm`:

```bash
(cd mock-exchange-apis && ./mvnw package -DskipTests)
(cd exchange-rate-comparator && ./mvnw package -DskipTests)
```

### 2. Construir y levantar los contenedores

```bash
docker compose up --build -d
```

### 3. Verificar que estén corriendo

```bash
docker compose ps
```

* **Comparador (Swagger UI):** `http://localhost:8080/q/swagger-ui`
* **Mock APIs (directas):**
  * `http://localhost:8081/mock/api1` (JSON)
  * `http://localhost:8081/mock/api2` (XML)
  * `http://localhost:8081/mock/api3` (JSON anidado)

### 4. Ver logs o detener los servicios

```bash
# Ver logs en tiempo real
docker compose logs -f

# Detener y eliminar los contenedores
docker compose down
```

## Credenciales y roles (RBAC)

Todos los endpoints del comparador requieren autenticación **Basic Auth** y validan el rol asignado:

| Usuario | Contraseña | Roles | Acceso permitido |
| --- | --- | --- | --- |
| `admin` | `admin123` | `ROLE_ADMIN`, `ROLE_COMPARATOR`, `ROLE_API1`, `ROLE_API2`, `ROLE_API3` | Todos los endpoints |
| `user_compare` | `passCompare` | `ROLE_COMPARATOR` | `POST /api/v1/exchange/best-offer` |
| `user_api1` | `pass1` | `ROLE_API1` | `POST /api/v1/exchange/api1` |
| `user_api2` | `pass2` | `ROLE_API2` | `POST /api/v1/exchange/api2` |
| `user_api3` | `pass3` | `ROLE_API3` | `POST /api/v1/exchange/api3` |

## Pruebas rápidas con `curl`

### Mejor oferta (200 OK — gana API2 con `6010.0`)

```bash
curl -i -u user_compare:passCompare -X POST http://localhost:8080/api/v1/exchange/best-offer \
  -H "Content-Type: application/json" \
  -d '{"sourceCurrency":"USD","targetCurrency":"DOP","amount":100}'
```

### Validación de roles (403 Forbidden)

```bash
curl -i -u user_api1:pass1 -X POST http://localhost:8080/api/v1/exchange/api2 \
  -H "Content-Type: application/json" \
  -d '{"sourceCurrency":"USD","targetCurrency":"DOP","amount":100}'
```

### Colección de Postman

Importa el archivo `Banreservas_Exchange_Rate_Comparator.postman_collection.json` en Postman (**Import → File**) para probar tanto el comparador con cada rol como las APIs simuladas directamente.

## Pruebas unitarias

```bash
# Comparador (incluye escenarios de fallo parcial y total)
(cd exchange-rate-comparator && ./mvnw test)

# Simulador de APIs externas
(cd mock-exchange-apis && ./mvnw test)
```