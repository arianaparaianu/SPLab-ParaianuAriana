
package org.example.designpatternslab.observer;

import org.example.designpatternslab.Book;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class AllBooksSubject {

    private final List<Observer> observers =
            new CopyOnWriteArrayList<>();

    public void attach(Observer observer) {
        observers.add(observer);
    }

    public void detach(Observer observer) {
        observers.remove(observer);
    }

    public void add(Book book) {
        for (Observer observer : observers) {
            observer.update(book);
        }
    }
}
