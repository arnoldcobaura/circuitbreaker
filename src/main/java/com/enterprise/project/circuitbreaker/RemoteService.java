package com.enterprise.project.circuitbreaker;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class RemoteService {

    @CircuitBreaker(name = "miCircuito", fallbackMethod = "fallback")
    @TimeLimiter(name = "miCircuito")
    public CompletableFuture<String> getData() {

        System.out.println("--------------------------");
        System.out.println("📞 Llamando al servicio externo...");

        return CompletableFuture.supplyAsync(() -> simularServicio());
    }

    private String simularServicio() {

        double r = Math.random();

        // 30% → Falla instantánea
        if (r < 0.3) {
            System.out.println("❌ Fallo instantáneo (simulado)");
            throw new RuntimeException("Falla simulada");
        }

        // 30% → Demora lenta → activará timeout
        if (r < 0.6) {
            System.out.println("⌛ Servicio DEMORADO... (3 segundos)");
            try {
                Thread.sleep(3000); // -> superará el timeout de 2s
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "OK (después de demorar)";
        }

        // 40% → Respuesta rápida
        System.out.println("✅ Servicio externo responde rápido");
        return "OK";
    }

    // Fallback compatible con CompletableFuture
    public CompletableFuture<String> fallback(Throwable e) {
        System.out.println("⚠️ Fallback activado → " + e.getClass().getSimpleName());
        return CompletableFuture.completedFuture("Servicio temporalmente no disponible (fallback)");
    }
}

