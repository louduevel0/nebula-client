package dev.nebula.core.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Markiert oeffentliche Methoden, die auf dem {@link EventBus} als Listener
 * registriert werden sollen. Die Methode muss genau einen Parameter vom
 * jeweiligen Event-Typ haben.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EventListener {
}