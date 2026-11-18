
package org.example.designpatternslab.commands;

import org.example.designpatternslab.observer.AllBooksSubject;

import org.example.designpatternslab.Book;
import org.example.designpatternslab.observer.AllBooksSubject;
import org.example.designpatternslab.persistence.CrudRepository;

public class CommandContext {

    private final CrudRepository<Book, Integer> booksRepository;
    private final AllBooksSubject allBooksSubject;

    public CommandContext(
            CrudRepository<Book, Integer> booksRepository,
            AllBooksSubject allBooksSubject) {
        this.booksRepository = booksRepository;
        this.allBooksSubject = allBooksSubject;
    }

    public CrudRepository<Book, Integer> getBooksRepository() {
        return booksRepository;
    }

    public AllBooksSubject getAllBooksSubject() {
        return allBooksSubject;
    }
}
