package com.os.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum OrderStatus {
    OPEN,
    IN_PROGRESS,
    FINISHED,
    CANCELED;

    /**
     * Returns true if transitioning from this status to the given next status is valid.
     * Valid transitions:
     *   OPEN → IN_PROGRESS, CANCELED
     *   IN_PROGRESS → FINISHED, CANCELED
     *   FINISHED → (none)
     *   CANCELED → (none)
     */
    public boolean canTransitionTo(OrderStatus next) {
        return getAllowedTransitions().contains(next);
    }

    public List<OrderStatus> getAllowedTransitions() {
        switch (this) {
            case OPEN:
                return Arrays.asList(IN_PROGRESS, CANCELED);
            case IN_PROGRESS:
                return Arrays.asList(FINISHED, CANCELED);
            case FINISHED:
            case CANCELED:
            default:
                return Collections.emptyList();
        }
    }
}