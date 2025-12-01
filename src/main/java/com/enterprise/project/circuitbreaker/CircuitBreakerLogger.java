package com.enterprise.project.circuitbreaker;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.event.CircuitBreakerOnStateTransitionEvent;
import io.github.resilience4j.circuitbreaker.event.CircuitBreakerEvent;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CircuitBreakerLogger {

    private final io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry registry;

    @PostConstruct
    public void registerListeners() {

        CircuitBreaker circuit = registry.circuitBreaker("miCircuito");

        circuit.getEventPublisher()
                .onStateTransition(this::onStateChange)
                .onError(this::onError)
                .onSuccess(this::onSuccess);

        System.out.println("📡 Listener de CircuitBreaker registrado para: miCircuito");
    }

    private void onStateChange(CircuitBreakerOnStateTransitionEvent event) {
        System.out.println("🔄 Estado del CircuitBreaker cambió: "
                + event.getStateTransition());
    }

    private void onError(CircuitBreakerEvent event) {
        System.out.println("❌ Error registrado por CircuitBreaker (" 
                + event.getEventType() + ")");
    }

    private void onSuccess(CircuitBreakerEvent event) {
        System.out.println("✅ Éxito registrado por CircuitBreaker (" 
                + event.getEventType() + ")");
    }
}
