package org.example.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractObservable<E> implements Observable<E> {

    private final List<Observer<E>> observers = new ArrayList<>();

    @Override
    public void addObserver(Observer<E> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(E event) {
        // iterate over a copy: an observer may unregister itself inside update()
        for (Observer<E> o : new ArrayList<>(observers))
            o.update(event);
    }
}