package com.sms.main.inventory.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "book_inventory")
public class BookInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String author;

    private String level;

    private String publishing;

    private Double price;

    private Integer quantity = 0;

    public BookInventory() {}

    public BookInventory(String title, String author, String level, String publishing, Double price, Integer quantity) {
        this.title = title;
        this.author = author;
        this.level = level;
        this.publishing = publishing;
        this.price = price;
        this.quantity = quantity;
    }
    
}