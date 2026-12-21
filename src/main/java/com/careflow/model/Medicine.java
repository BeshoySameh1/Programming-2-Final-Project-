package com.careflow.model;

import com.careflow.exception.OutOfStockException;
import com.careflow.exception.ValidationException;
import java.io.Serializable;

public class Medicine implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private double price;
    private int stock;
    private int minStock;

    public Medicine(String id, String name, double price, int stock, int minStock) {
        if (id == null || id.trim().isEmpty()) throw new ValidationException("Medicine id is required.");
        if (name == null || name.trim().isEmpty()) throw new ValidationException("Medicine name is required.");
        if (price < 0 || Double.isNaN(price)) throw new ValidationException("Price cannot be negative.");
        if (stock < 0) throw new ValidationException("Stock cannot be negative.");
        if (minStock < 0) throw new ValidationException("Reorder level cannot be negative.");
        this.id = id; this.name = name.trim(); this.price = price;
        this.stock = stock; this.minStock = minStock;
    }

    @Override public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public int getMinStock() { return minStock; }

    public boolean isOutOfStock() { return stock == 0; }
    public boolean isLowStock() { return stock <= minStock; }

    /** Removes stock. The caller is expected to have checked availability; this is the last line of defence. */
    public void removeStock(int quantity) {
        if (quantity <= 0) throw new ValidationException("Quantity must be positive.");
        if (quantity > stock)
            throw new OutOfStockException(name + ": requested " + quantity + " but only " + stock + " in stock.");
        stock -= quantity;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) throw new ValidationException("Quantity to add must be positive.");
        stock += quantity;
    }

    @Override public String toString() { return name + " (stock " + stock + ")"; }
}
