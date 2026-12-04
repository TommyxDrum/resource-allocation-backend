package it.tommasofloro.resource_allocation_backend.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1000)
public class ServiceLoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(ServiceLoggingAspect.class);

    private static final double SLOW_METHOD_THRESHOLD_MS = 500.0;

    // Seleziona i metodi annotati con @LogExecution.
    @Pointcut("@annotation(it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution)")
    public void logExecutionPointcut() {
    }

    @Around("logExecutionPointcut()")
    public Object logMethodExecution(
            ProceedingJoinPoint joinPoint) throws Throwable {

        String methodName = joinPoint.getSignature().toShortString();

        // Registra l'inizio dell'esecuzione.
        log.debug("Avvio del metodo {}", methodName);

        long startTime = System.nanoTime();

        Throwable failure = null;

        try {

            // Prosegue la catena degli interceptor.
            return joinPoint.proceed();

        } catch (Throwable ex) {

            // Memorizza l'eccezione e la rilancia.
            failure = ex;

            throw ex;

        } finally {

            // Calcola la durata dell'esecuzione in millisecondi.
            double durationMs = (System.nanoTime() - startTime)
                    / 1_000_000.0;

            if (failure != null) {

                // Registra la conclusione con eccezione.
                log.debug(
                        "Metodo {} terminato in {} ms con eccezione {}: {}",
                        methodName,
                        durationMs,
                        failure.getClass().getSimpleName(),
                        failure.getMessage());

            } else if (durationMs > SLOW_METHOD_THRESHOLD_MS) {

                // Segnala un'esecuzione particolarmente lenta.
                log.warn(
                        "Esecuzione lenta del metodo {}: {} ms",
                        methodName,
                        durationMs);

            } else {

                // Registra la conclusione senza eccezioni.
                log.debug(
                        "Metodo {} terminato senza errori in {} ms",
                        methodName,
                        durationMs);
            }
        }
    }
}