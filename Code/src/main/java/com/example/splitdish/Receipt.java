package com.example.splitdish;
import java.util.ArrayList;

public class Receipt {
    private String restaurantName;
    private ArrayList<ReceiptItem> items;
    private double tax;
    private double total;

    // The original total extracted from the receipt image.
    // Null if the receipt was created through manual entry.
    private Double reportedTotal;
    
    public Receipt(String restaurantName){
        this.restaurantName = restaurantName;
        this.items = new ArrayList<>();
    }

    public String getRestaurantName(){
        return this.restaurantName;
    }

    public void setRestaurantName(String name){
        this.restaurantName = name;
    }

    public ArrayList<ReceiptItem> getItems() {
        return items;
    }

    public void addItem(ReceiptItem item){
        items.add(item);
        recalculateTotal();
    }

    public void removeItem(ReceiptItem item){
        items.remove(item);
        recalculateTotal();
    }

    public double getSubtotal(){
        double runningSubTotal = 0;
        for(int i = 0; i < items.size(); i++){
            runningSubTotal += items.get(i).getPrice();
        }
        return runningSubTotal;
    }

    public void recalculateTotal() {
        this.total = getSubtotal() + tax;
    }

    public double getTax(){
        return this.tax;
    }

    public void setTax(double tax){
        this.tax = tax;
        recalculateTotal();
        
    }

    public double getTotal(){
        return this.total;
        
    }

    /**
     * Returns the original total extracted from the receipt image.
     *
     * @return The reported total, or null for manual entry.
     */
    public Double getReportedTotal() {
        return this.reportedTotal;
    }

    /**
     * Stores the original total extracted from the receipt image.
     *
     * @param reportedTotal The total printed on the receipt.
     */
    public void setReportedTotal(Double reportedTotal) {
        this.reportedTotal = reportedTotal;
    }

}
