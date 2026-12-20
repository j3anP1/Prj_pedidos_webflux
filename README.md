# Prj_pedidos_webflux

API REST reactiva de consultas de pedidos desarrollada con **Java 17** y **Spring Boot WebFlux** (sin base de datos, con almacenamiento en memoria), integrando programación funcional, flujos reactivos no bloqueantes y pruebas automatizadas.

Proyecto desarrollado como taller individual para la asignatura **Programación Avanzada** (Nivel 7 — NRC 36759) de la Universidad de las Fuerzas Armadas ESPE.

## Tecnologías y versiones

- **Java:** 17 (ejecutado sobre Oracle OpenJDK 21.0.2)
- **Spring Boot:** 4.2.1
- **Spring WebFlux** (`spring-boot-starter-webflux` / Netty)
- **Project Reactor** (`reactor-core` / `reactor-test`)
- **Pruebas:** JUnit 5, `StepVerifier` y `WebTestClient` (`spring-boot-starter-webflux-test`)
- **Gestor de dependencias:** Apache Maven

## Estructura del proyecto

El proyecto sigue una arquitectura por capas con inyección de dependencias por constructor:

```text
src/
├── main/java/ec/edu/espe/prj_pedidos_webflux/
│   ├── model/
│   │   └── Pedido.java
│   ├── service/
│   │   └── PedidoService.java
│   ├── controller/
│   │   └── PedidoController.java
│   └── PrjPedidosWebfluxApplication.java
└── test/java/ec/edu/espe/prj_pedidos_webflux/
    ├── service/
    │   └── PedidoServiceTest.java
    └── controller/
        └── PedidoControllerIntegrationTest.java
```

## Funcionalidades implementadas

### Programación funcional (`PedidoService`)
- `Predicate<Pedido>`: filtra pedidos con estado `APROBADO` y `total >= 100`.
- `Function<Pedido, String>`: transforma el nombre del cliente a mayúsculas.
- `Consumer<String>`: imprime un resumen en consola de los clientes aprobados.
- `Supplier<String>`: provee el mensaje de estado del proceso (`"PROCESANDO"`).
- **Streams API (`clientesAprobadosOrdenados`)**: encadena `filter()`, `map()`, `distinct()`, `sorted()` y la operación terminal `toList()` sin modificar la colección original.

### Programación reactiva y endpoints REST / SSE (`PedidoController`)

| Método | Endpoint | Tipo de retorno | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/pedidos` | `Flux<Pedido>` | Retorna el listado completo de pedidos en memoria (`200 OK`). |
| `GET` | `/api/pedidos/aprobados` | `Flux<Pedido>` | Retorna únicamente pedidos con estado `APROBADO` y `total >= 100` (`200 OK`). |
| `GET` | `/api/pedidos/{id}` | `Mono<ResponseEntity<Pedido>>` | Retorna el pedido solicitado (`200 OK`) o `404 Not Found` si no existe. |
| `GET` | `/api/pedidos/eventos` | `Flux<Pedido>` (`text/event-stream`) | Emite 5 eventos SSE progresivos con `delayElements(Duration.ofSeconds(1))` sin bloquear hilos. |

## Cómo ejecutar el proyecto

### 1. Clonar el repositorio
```bash
git clone https://github.com/<tu-usuario>/Prj_pedidos_webflux.git
cd Prj_pedidos_webflux
```

### 2. Iniciar la aplicación
```bash
./mvnw spring-boot:run
```
En Windows:
```cmd
mvnw.cmd spring-boot:run
```

La API quedará disponible en `http://localhost:8080`.

### 3. Probar los endpoints con `curl`
```bash
# Listado completo
curl http://localhost:8080/api/pedidos

# Pedidos aprobados >= 100
curl http://localhost:8080/api/pedidos/aprobados

# Pedido existente (200 OK)
curl -i http://localhost:8080/api/pedidos/1

# Pedido inexistente (404 Not Found)
curl -i http://localhost:8080/api/pedidos/99

# Flujo SSE progresivo (5 eventos, 1 cada segundo)
curl -N http://localhost:8080/api/pedidos/eventos
```

## Pruebas automatizadas

El proyecto incluye **6 pruebas automatizadas**:
- **4 pruebas unitarias** en `PedidoServiceTest` con JUnit 5, patrón **AAA** (*Arrange–Act–Assert*) y `StepVerifier`:
  1. Filtrado de pedidos aprobados con `total >= 100`.
  2. Exclusión de pedidos pendientes.
  3. Ordenamiento alfabético y eliminación de nombres duplicados con Streams.
  4. Consulta de un identificador inexistente (`Mono` vacío).
- **2 pruebas de integración** en `PedidoControllerIntegrationTest` con `@WebFluxTest` y `WebTestClient`:
  1. `GET /api/pedidos/aprobados` → `200 OK` y validación JSON.
  2. `GET /api/pedidos/99` → `404 Not Found`.

Para ejecutar todas las pruebas:
```bash
./mvnw test
```


## Autor

**Guadalupe Jean Pierre**  
Carrera de Tecnologías de la Información en Línea | NRC 36759  
Universidad de las Fuerzas Armadas ESPE
