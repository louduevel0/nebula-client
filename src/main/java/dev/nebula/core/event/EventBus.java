package dev.nebula.core.event;

import dev.nebula.NebulaClient;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Einfacher synchroner Event-Bus.
 *
 * <p>Listener werden per {@link EventListener}-Annotation gemeldet. Das Feuer
 * der Events laeupt synchron auf dem Client-Thread; es gibt keine
 * Asynchronitaet und keine Prioritaeten (bewusst simple Holdung).</p>
 */
public class EventBus {
    private record Listener(Object instance, Method method) {
    }

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Registriert alle {@link EventListener}-Methoden des uebergebenen Objekts.
     */
    public void register(Object listener) {
        if (listener == null) {
            return;
        }
        for (Method method : listener.getClass().getMethods()) {
            if (method.isAnnotationPresent(EventListener.class) && method.getParameterCount() == 1) {
                method.setAccessible(true);
                listeners.add(new Listener(listener, method));
            }
        }
    }

    /**
     * Entfernt alle Listener, die zu dem uebergebenen Objekt gehoeren.
     */
    public void unregister(Object listener) {
        listeners.removeIf(entry -> entry.instance() == listener);
    }

    /**
     * Feuert ein Event synchron an alle passenden Listener. Exceptions in
     * Hearern werden geloggt und unterdrueckt, damit ein kaputter Handler
     * den Client nicht crashen laesst.
     */
    public void fire(Event event) {
        for (Listener listener : listeners) {
            if (listener.method().getParameterTypes()[0].isInstance(event)) {
                try {
                    listener.method().invoke(listener.instance(), event);
                } catch (Throwable throwable) {
                    NebulaClient.LOGGER.error("Event-Handler {} fuer {} fehlgeschlagen",
                            listener.method(), event.getClass().getSimpleName(), throwable);
                }
            }
        }
    }

    public void clear() {
        listeners.clear();
    }

    public int getListenerCount() {
        return listeners.size();
    }
}