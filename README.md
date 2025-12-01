# 📌 Proyecto de Ejemplo --- Circuit Breaker con Resilience4j (Spring Boot 3)

Este proyecto demuestra cómo implementar **Circuit Breaker +
TimeLimiter** usando **Resilience4j** en Spring Boot 3.

------------------------------------------------------------------------

## 🚀 Características

-   Circuit Breaker con ventana deslizante de 5 llamadas\
-   Timeouts configurados con `TimeLimiter`\
-   Servicio remoto simulado que:
    -   responde bien
    -   falla
    -   se demora (para activar timeout)
-   Logs del estado del Circuit Breaker
-   Endpoints Actuator para monitoreo

------------------------------------------------------------------------

## 📂 Estructura

    src/main/java/com/enterprise/project/circuitbreaker/
    ├── DemoController.java
    ├── RemoteService.java
    └── CircuitBreakerLogger.java

------------------------------------------------------------------------

## 🧪 Ejecución

### 1️⃣ Levantar la aplicación

``` bash
mvn spring-boot:run
```

### 2️⃣ Llamar al endpoint

``` bash
curl http://localhost:8080/test
```

------------------------------------------------------------------------

## 📡 Endpoints Actuator

  -------------------------------------------------------------------------------------------------
  Endpoint                                                Descripción
  ------------------------------------------------------- -----------------------------------------
  `/actuator/health`                                      Estado de la aplicación y del Circuit
                                                          Breaker

  `/actuator/circuitbreakers`                             Estado detallado del circuito

  `/actuator/metrics`                                     Lista de métricas

  `/actuator/metrics/resilience4j.circuitbreaker.state`   Estado del circuito (numérico)
  -------------------------------------------------------------------------------------------------

Ejemplo:

``` bash
curl http://localhost:8080/actuator/circuitbreakers
```

------------------------------------------------------------------------

## 🧠 Código del servicio

``` java
@Service
@RequiredArgsConstructor
public class RemoteService {

    @CircuitBreaker(name = "miCircuito", fallbackMethod = "fallback")
    @TimeLimiter(name = "miCircuito")
    public CompletableFuture<String> getData() {

        System.out.println("\n--------------------------");
        System.out.println("📞 Llamando al servicio externo...");

        return CompletableFuture.supplyAsync(() -> {

            double r = Math.random();

            if (r < 0.33) {
                System.out.println("❌ Fallo instantáneo (simulado)");
                throw new RuntimeException("Fallo simulado");
            }

            if (r < 0.66) {
                System.out.println("⌛ Servicio DEMORADO... (3 segundos)");
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            } else {
                System.out.println("✅ Servicio externo responde rápido");
            }

            return "Datos correctos del servicio";
        });
    }

    public CompletableFuture<String> fallback(Throwable e) {
        System.out.println("⚠️ Fallback activado → " + e.getClass().getSimpleName());
        return CompletableFuture.completedFuture("Servicio temporalmente no disponible (fallback)");
    }
}
```

------------------------------------------------------------------------

## ⚙️ `application.yml`

``` yaml
server:
  port: 8080

resilience4j:
  circuitbreaker:
    instances:
      miCircuito:
        failure-rate-threshold: 50
        sliding-window-size: 5
        wait-duration-in-open-state: 5s

  timelimiter:
    instances:
      miCircuito:
        timeout-duration: 2s

management:
  endpoints:
    web:
      exposure:
        include: health, info, metrics, circuitbreakers
  endpoint:
    health:
      show-details: always
```

------------------------------------------------------------------------

## 📊 Estados del Circuit Breaker

  Estado      Significado
  ----------- ----------------------------------
  CLOSED      Opera normal
  OPEN        Demasiados fallos, corta el paso
  HALF_OPEN   Prueba si ya se recuperó
  CLOSED      Si las pruebas salen bien

------------------------------------------------------------------------

## 🏁 Listo

Ya puedes monitorear fallas, timeouts, métricas y estados del Circuit
Breaker.
