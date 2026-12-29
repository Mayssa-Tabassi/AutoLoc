package tn.esprit.autoloc_api.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(ServiceLoggingAspect.class);

    // 1. AVANT l'exécution
    @Before("execution(public * tn.esprit.autoloc_api.service..*(..))")
    public void logBefore(JoinPoint joinPoint) {

        log.info("[BEFORE] Début de {}",
                joinPoint.getSignature().getName());

        log.info("[BEFORE] Arguments : {}",
                Arrays.deepToString(joinPoint.getArgs()));
    }

    // 2. APRÈS une exécution réussie
    @AfterReturning(
            pointcut = "execution(public * tn.esprit.autoloc_api.service..*(..))",
            returning = "result"
    )
    public void logAfterReturning(
            JoinPoint joinPoint, Object result) {

        log.info("[AFTER RETURNING] Méthode {} terminée avec succès",
                joinPoint.getSignature().getName());

        log.info("[AFTER RETURNING] Résultat : {}", result);
    }

    // 3. APRÈS une exception
    @AfterThrowing(
            pointcut = "execution(public * tn.esprit.autoloc_api.service..*(..))",
            throwing = "exception"
    )
    public void logAfterThrowing(
            JoinPoint joinPoint, Throwable exception) {

        log.error("[AFTER THROWING] Exception dans {} : {}",
                joinPoint.getSignature().getName(),
                exception.getMessage(), exception);
    }

    // 4. APRÈS l'exécution dans tous les cas
    @After("execution(public * tn.esprit.autoloc_api.service..*(..))")
    public void logAfter(JoinPoint joinPoint) {

        log.info("[AFTER] Fin de la méthode {}",
                joinPoint.getSignature().getName());
    }

    // 5. AUTOUR de l'exécution
    @Around("execution(public * tn.esprit.autoloc_api.service..*(..))")
    public Object measureExecutionTime(
            ProceedingJoinPoint joinPoint) throws Throwable {

        long start = System.currentTimeMillis();

        log.info("[AROUND] Entrée dans {}",
                joinPoint.getSignature().getName());

        try {
            return joinPoint.proceed();

        } finally {
            long duration = System.currentTimeMillis() - start;

            log.info("[AROUND] Durée de {} : {} ms",
                    joinPoint.getSignature().getName(),
                    duration);
        }
    }
}