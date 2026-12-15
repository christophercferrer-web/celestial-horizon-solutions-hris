package com.sms.main.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String author;

    private String level;

    private String publishing;

    private Double price;

    // Constructors
    public Book() {}
    
    public Book(String title, String author, String level, String publishing, Double price) {
        this.title = title;
        this.author = author;
        this.level = level;
        this.publishing = publishing;
        this.price = price;
    }
    
}