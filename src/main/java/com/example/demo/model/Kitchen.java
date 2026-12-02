package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "kitchens")
public class Kitchen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private int sortOrder = 0;

    @Column(length = 120)
    private String printerHost;

    @Column(nullable = false)
    private int printerPort = 9100;

    @Column(nullable = false)
    private int printerCopies = 2;

    @Column(nullable = false)
    private boolean printerEnabled = true;

    @Column(nullable = false)
    private int receiptColumns = 32;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public String getPrinterHost() { return printerHost; }
    public void setPrinterHost(String printerHost) { this.printerHost = printerHost; }
    public int getPrinterPort() { return printerPort; }
    public void setPrinterPort(int printerPort) { this.printerPort = printerPort; }
    public int getPrinterCopies() { return printerCopies; }
    public void setPrinterCopies(int printerCopies) { this.printerCopies = printerCopies; }
    public boolean isPrinterEnabled() { return printerEnabled; }
    public void setPrinterEnabled(boolean printerEnabled) { this.printerEnabled = printerEnabled; }
    public int getReceiptColumns() { return receiptColumns; }
    public void setReceiptColumns(int receiptColumns) { this.receiptColumns = receiptColumns; }
    public Long getVersion() { return version; }
}
