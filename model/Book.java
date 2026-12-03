package com.algohub.model;

/**
 * Book model used in the Library Binary Search Tree (BST).
 * Books are ordered by their unique ISBN id.
 */
public class Book implements Comparable<Book> {

    private final int    id;       // acts as ISBN key for BST ordering
    private final String title;
    private final String author;
    private final String genre;
    private       boolean available;

    public Book(int id, String title, String author, String genre) {
        this.id        = id;
        this.title     = title;
        this.author    = author;
        this.genre     = genre;
        this.available = true;
    }

    @Override
    public int compareTo(Book other) {
        return Integer.compare(this.id, other.id);
    }

    public int     getId()        { return id; }
    public String  getTitle()     { return title; }
    public String  getAuthor()    { return author; }
    public String  getGenre()     { return genre; }
    public boolean isAvailable()  { return available; }
    public void    setAvailable(boolean a) { this.available = a; }

    @Override
    public String toString() {
        return String.format("ISBN:%-5d  %-30s  %-20s  %-15s  [%s]",
                id, title, author, genre, available ? "Available" : "Checked Out");
    }
}
