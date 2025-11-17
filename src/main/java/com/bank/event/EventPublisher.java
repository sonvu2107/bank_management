package com.bank.event;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Event publisher using Observer pattern
 * Publishes events to all registered listeners
 */
public class EventPublisher {
    private static EventPublisher instance;
    private final List<BankEventListener> listeners;
    private final ExecutorService executorService;
    
    private EventPublisher() {
        this.listeners = new ArrayList<>();
        this.executorService = Executors.newFixedThreadPool(10);
    }
    
    public static synchronized EventPublisher getInstance() {
        if (instance == null) {
            instance = new EventPublisher();
        }
        return instance;
    }
    
    /**
     * Register an event listener
     */
    public void subscribe(BankEventListener listener) {
        synchronized (listeners) {
            if (!listeners.contains(listener)) {
                listeners.add(listener);
            }
        }
    }
    
    /**
     * Unregister an event listener
     */
    public void unsubscribe(BankEventListener listener) {
        synchronized (listeners) {
            listeners.remove(listener);
        }
    }
    
    /**
     * Publish an event to all listeners
     */
    public void publish(BankEvent event) {
        List<BankEventListener> currentListeners;
        synchronized (listeners) {
            currentListeners = new ArrayList<>(listeners);
        }
        
        // Notify all listeners asynchronously
        for (BankEventListener listener : currentListeners) {
            executorService.submit(() -> {
                try {
                    listener.onEvent(event);
                } catch (Exception e) {
                    System.err.println("Error notifying event listener: " + e.getMessage());
                }
            });
        }
    }
    
    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executorService.shutdown();
    }
}

