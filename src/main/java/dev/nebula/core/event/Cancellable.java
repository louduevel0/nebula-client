package dev.nebula.core.event;

/**
 * Von Events, die von Hearern abgebrochen (canceln) werden koennen.
 */
public interface Cancellable {
    boolean isCancelled();

    void setCancelled(boolean cancelled);
}