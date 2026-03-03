package com.revshop.service;

/**
 * Simple in-memory session context for the console app.
 * Holds the currently logged-in user's id so that
 * other services don't need to ask for it explicitly.
 */
public class SessionContext {

    private static Integer currentUserId;
    private static Integer currentSellerId;

    public static Integer getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(Integer userId) {
        currentUserId = userId;
    }

    public static Integer getCurrentSellerId() {
        return currentSellerId;
    }

    public static void setCurrentSellerId(Integer sellerId) {
        currentSellerId = sellerId;
    }

    public static void clear() {
        currentUserId = null;
        currentSellerId = null;
    }
}

