package com.salesdash.model;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** A single sales order line, stored in the Firestore "sales" collection. */
public class Sale {

    @DocumentId
    private String id;

    @NotBlank(message = "Product name is required")
    private String productName;

    private String category;
    private String customerName;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;

    @DecimalMin(value = "0.0", inclusive = false, message = "Unit price must be greater than 0")
    private double unitPrice;

    /** ISO date, yyyy-MM-dd */
    @NotBlank(message = "Sale date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Sale date must be yyyy-MM-dd")
    private String saleDate;

    public Sale() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public String getSaleDate() { return saleDate; }
    public void setSaleDate(String saleDate) { this.saleDate = saleDate; }

    /** Derived value; not persisted in Firestore. */
    @Exclude
    public double getTotal() {
        return Math.round(quantity * unitPrice * 100.0) / 100.0;
    }
}
