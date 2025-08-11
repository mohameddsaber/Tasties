package model;

public class CartItem {
    private String name;
    private int imageResId; // drawable resource id
    private double price;
    private int quantity; // new


    public CartItem(String name, int imageResId,double price) {
        this.name = name;
        this.imageResId = imageResId;
        this.price=price;
        this.quantity = 1; //
    }

    public String getName() {
        return name;
    }

    public int getImageResId() {
        return imageResId;
    }
    public double getPrice() {return price;}
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
