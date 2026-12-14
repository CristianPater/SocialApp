package org.example.observer;

/** What changed. Observers use it to decide what to reload. */
public enum ChangeEvent {
    USERS_CHANGED,
    FRIENDSHIPS_CHANGED,
    REQUESTS_CHANGED
}