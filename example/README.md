# Order Processing Lab

Proyecto personal enfocado en aprender y demostrar concurrencia, asincronismo y resiliencia en aplicaciones backend con Spring Boot.

## Objetivo

Construir un sistema de procesamiento de ordenes que evolucione desde una implementacion secuencial hacia una solucion concurrente, resiliente y escalable, simulando escenarios reales de sistemas distribuidos.

## Que vas a aprender

- Concurrencia en Java (`Threads`, `Executors`)
- `CompletableFuture`
- Manejo de thread pools
- Async en Spring Boot (`@Async`)
- Problemas reales:
  - Race conditions
  - Bloqueos
  - Saturacion de recursos
- Resiliencia:
  - Timeouts
  - Retries
  - Circuit Breaker
  - Bulkhead
- Testing concurrente
- Metricas y observabilidad

## Arquitectura del sistema

El sistema simula el flujo de creacion de una orden:

```text
POST /orders
 ├─ Consultar usuario
 ├─ Validar stock
 ├─ Calcular precio
 ├─ Procesar pago
 ├─ Guardar orden
 └─ Enviar notificacion
```

## Stack tecnologico

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 / PostgreSQL
- Lombok
- Resilience4j
- Spring Boot Actuator
- Micrometer
- JUnit 5

## Estructura del proyecto

```text
src/main/java/com/tobias/orderlab
 ├─ config
 │   ├─ AsyncConfig.java
 │   └─ ResilienceConfig.java
 ├─ order
 │   ├─ OrderController.java
 │   ├─ OrderService.java
 │   ├─ OrderRepository.java
 │   ├─ Order.java
 │   ├─ OrderStatus.java
 │   └─ dto/
 ├─ clients
 │   ├─ UserClient.java
 │   ├─ StockClient.java
 │   ├─ PricingClient.java
 │   ├─ PaymentClient.java
 │   └─ NotificationClient.java
 └─ shared
     ├─ SleepUtils.java
     └─ BusinessException.java
```

## Como correr el proyecto

### Windows (PowerShell)

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux/macOS

```bash
./mvnw spring-boot:run
```

## Endpoint principal

### Crear orden

`POST /orders`

Ejemplo de request:

```json
{
  "userId": 1,
  "productId": 10,
  "quantity": 2
}
```

## Fases del proyecto

## Orden de trabajo con OpenSpec

El README se resuelve como una serie de cambios incrementales. Cada change debe
cerrar una etapa funcional antes de pasar a la siguiente:

1. `implement-sequential-order-flow`
   - Implementar el flujo secuencial inicial de creacion de ordenes.
   - Crear controller, service, entidad, repository, DTOs y clientes simulados.
   - Dejar una baseline funcional y medible antes de introducir concurrencia.
2. `parallelize-order-prerequisites-with-completablefuture`
   - Paralelizar llamadas independientes usando `CompletableFuture`.
   - Comparar el tiempo total contra la implementacion secuencial.
3. `configure-order-processing-executor`
   - Agregar un thread pool controlado para evitar depender del common pool.
   - Exponer configuracion de concurrencia y recursos.
4. `add-spring-async-clients`
   - Introducir `@Async` y servicios asincronicos administrados por Spring.
   - Mantener el contrato funcional del flujo de ordenes.
5. `add-resilience4j-payment-protection`
   - Agregar timeout, retry, circuit breaker y bulkhead para clientes externos.
   - Priorizar el flujo de pago como primer caso de resiliencia.
6. `add-concurrent-order-tests`
   - Cubrir casos concurrentes, errores esperados y comparaciones de performance.
7. `add-actuator-metrics-and-observability`
   - Agregar logs, metricas y endpoints de observabilidad.
   - Medir tiempos de respuesta, errores y uso de threads.

### Fase 1 - Implementacion secuencial

**Objetivo:** entender el problema de performance.

**Flujo:**

```java
User user = userClient.getUser(id);
Stock stock = stockClient.checkStock(productId);
Price price = pricingClient.calculatePrice(productId);
Payment payment = paymentClient.processPayment(user.id(), price.amount());
```

**Resultado esperado:** tiempo total = suma de todos los tiempos.

### Fase 2 - Concurrencia con CompletableFuture

**Objetivo:** paralelizar tareas independientes.

```java
CompletableFuture<User> userFuture =
    CompletableFuture.supplyAsync(() -> userClient.getUser(id));

CompletableFuture<Stock> stockFuture =
    CompletableFuture.supplyAsync(() -> stockClient.checkStock(productId));

CompletableFuture<Price> priceFuture =
    CompletableFuture.supplyAsync(() -> pricingClient.calculatePrice(productId));

CompletableFuture.allOf(userFuture, stockFuture, priceFuture).join();
```

**Resultado esperado:** tiempo total ~= la tarea mas lenta.

### Fase 3 - Configuracion de Thread Pool

**Objetivo:** controlar concurrencia y recursos.

```java
ExecutorService executor = Executors.newFixedThreadPool(10);
CompletableFuture.supplyAsync(() -> servicio(), executor);
```

### Fase 4 - Async con Spring Boot

**Configuracion:**

```java
@EnableAsync
@Configuration
public class AsyncConfig {
}
```

**Uso:**

```java
@Async
public CompletableFuture<User> getUserAsync(Long id) {
    return CompletableFuture.completedFuture(userClient.getUser(id));
}
```

### Fase 5 - Resiliencia

**Objetivo:** evitar que el sistema falle ante errores externos.

Implementar:

- Timeout
- Retry
- Circuit Breaker
- Bulkhead

Ejemplo conceptual:

```java
@CircuitBreaker(name = "paymentService", fallbackMethod = "fallback")
@Retry(name = "paymentService")
public Payment processPayment(...) {
    ...
}
```

### Fase 6 - Testing

Casos a cubrir:

- Crear orden correctamente
- Fallo por falta de stock
- Fallback cuando falla payment
- Comparacion de performance (sync vs async)
- Multiples requests concurrentes

### Fase 7 - Observabilidad

Agregar:

- Logs estructurados
- Metricas con Actuator
- Monitoreo de:
  - tiempos de respuesta
  - uso de threads
  - errores

## Conceptos clave del proyecto

### Concurrencia

Ejecutar multiples tareas al mismo tiempo.

### Thread Pool

Reutilizacion de threads para mejorar performance.

### CompletableFuture

Permite:

- Paralelizar tareas
- Encadenar operaciones
- Manejar errores async

### Resiliencia

Capacidad del sistema para seguir funcionando ante fallos.

## Objetivo final

Ser capaz de responder en una entrevista:

- Como paralelizas llamadas a multiples servicios?
- Que pasa si un servicio falla?
- Como evitas saturar tu sistema?
- Como manejas miles de requests concurrentes?
- Como disenas un sistema resiliente?

## Proximos pasos (opcional)

- Migrar a microservicios reales
- Integrar Kafka/RabbitMQ
- Usar Virtual Threads (Java 21)
- Implementar rate limiting
- Agregar cache (Redis)

## Autor

**Tobias Moreno**  
Desarrollador Backend enfocado en sistemas escalables y resilientes.
