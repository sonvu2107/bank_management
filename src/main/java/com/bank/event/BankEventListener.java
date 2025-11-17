package com.bank.event;

/**
 * Interface for event listeners
 */
public interface BankEventListener {
    /**
     * Handle an event
     */
    void onEvent(BankEvent event);
}

