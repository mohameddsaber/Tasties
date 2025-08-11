package com.example.tasties;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

public class CheckoutActivity extends AppCompatActivity {

    private TextView subtotalText, deliveryFeeText, taxText, totalText;
    private TextInputEditText nameEditText, phoneEditText, addressEditText, instructionsEditText;
    private RadioGroup paymentMethodRadioGroup;
    private Button placeOrderBtn;
    private CartManager cartManager;


    private double subtotal = 0.0;
    private double deliveryFee = 2.99;
    private double taxRate = 0.08; // 8% tax rate
    private double tax = 0.0;
    private double total = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Initialize cart manager
        cartManager = CartManager.getInstance();

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.checkoutToolbar);
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initializeViews();
        getCartTotal();
        calculateAndDisplayTotals();
        setupListeners();
    }

    private void initializeViews() {
        // Order summary TextViews
        subtotalText = findViewById(R.id.subtotalText);
        deliveryFeeText = findViewById(R.id.deliveryFeeText);
        taxText = findViewById(R.id.taxText);
        totalText = findViewById(R.id.totalText);

        // Input fields
        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        addressEditText = findViewById(R.id.addressEditText);
        instructionsEditText = findViewById(R.id.instructionsEditText);

        // Payment method and button
        paymentMethodRadioGroup = findViewById(R.id.paymentMethodRadioGroup);
        placeOrderBtn = findViewById(R.id.placeOrderBtn);
    }

    private void getCartTotal() {
        // Get the cart total passed from CartActivity
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("CART_TOTAL")) {
            subtotal = intent.getDoubleExtra("CART_TOTAL", 0.0);
        }
    }

    private void calculateAndDisplayTotals() {
        // Calculate tax based on subtotal
        tax = subtotal * taxRate;

        // Calculate total
        total = subtotal + deliveryFee + tax;

        // Display all amounts
        subtotalText.setText("$" + String.format("%.2f", subtotal));
        deliveryFeeText.setText("$" + String.format("%.2f", deliveryFee));
        taxText.setText("$" + String.format("%.2f", tax));
        totalText.setText("$" + String.format("%.2f", total));
    }

    private void setupListeners() {
        placeOrderBtn.setOnClickListener(v -> {
            if (validateInputs()) {
                processOrder();
            }
        });
    }

    private boolean validateInputs() {
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();

        if (name.isEmpty()) {
            nameEditText.setError("Name is required");
            nameEditText.requestFocus();
            return false;
        }

        if (phone.isEmpty()) {
            phoneEditText.setError("Phone number is required");
            phoneEditText.requestFocus();
            return false;
        }

        if (address.isEmpty()) {
            addressEditText.setError("Delivery address is required");
            addressEditText.requestFocus();
            return false;
        }

        // Check if payment method is selected
        int selectedPaymentId = paymentMethodRadioGroup.getCheckedRadioButtonId();
        if (selectedPaymentId == -1) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void processOrder() {
        // Get form data
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String instructions = instructionsEditText.getText().toString().trim();

        // Get selected payment method
        String paymentMethod = getSelectedPaymentMethod();

        // Here you would typically:
        // 1. Save order to database
        // 2. Send order to server
        // 3. Process payment (if not cash on delivery)
        // 4. Show confirmation
        cartManager.clearCart();
        // Show order confirmation dialog
        showOrderConfirmationDialog(name, phone, address, paymentMethod, instructions);
    }

    private void showOrderConfirmationDialog(String name, String phone, String address,
                                             String paymentMethod, String instructions) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);

        // Create custom layout for the dialog
        android.view.LayoutInflater inflater = getLayoutInflater();
        android.view.View dialogView = inflater.inflate(android.R.layout.select_dialog_item, null);

        // Create a more detailed dialog
        String orderSummary = "Order Placed Successfully!\n\n" +
                "Customer Details:\n" +
                "• Name: " + name + "\n" +
                "• Phone: " + phone + "\n" +
                "• Address: " + address + "\n\n" +
                "Payment Method: " + paymentMethod + "\n\n" +
                "Order Summary:\n" +
                "• Subtotal: $" + String.format("%.2f", subtotal) + "\n" +
                "• Delivery Fee: $" + String.format("%.2f", deliveryFee) + "\n" +
                "• Tax: $" + String.format("%.2f", tax) + "\n" +
                "• Total: $" + String.format("%.2f", total);

        if (!instructions.isEmpty()) {
            orderSummary += "\n\nSpecial Instructions:\n" + instructions;
        }

        orderSummary += "\n\nEstimated delivery time:2-5 days";

        builder.setTitle("✅ Order Confirmation")
                .setMessage(orderSummary)
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton("Continue Shopping", (dialog, which) -> {
                    dialog.dismiss();
                    // Go back to main/home activity
                    Intent intent = new Intent(CheckoutActivity.this, MenuActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })

                .setCancelable(false); // Prevent dismissing by clicking outside

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        // Optional: Style the dialog buttons
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
    }

    private String getSelectedPaymentMethod() {
        int selectedId = paymentMethodRadioGroup.getCheckedRadioButtonId();

        if (selectedId == R.id.cashOnDeliveryRadio) {
            return "Cash on Delivery";
        } else if (selectedId == R.id.creditCardRadio) {
            return "Credit/Debit Card";
        } else if (selectedId == R.id.paypalRadio) {
            return "PayPal";
        } else if (selectedId == R.id.digitalWalletRadio) {
            return "Digital Wallet";
        }

        return "Unknown";
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            // Handle back button
            finish();
            return true;
        } else if (id == R.id.menu_home) {
            Intent intent = new Intent(this, MenuActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_cart) {
            // Go back to cart
            finish(); // This will return to CartActivity
            return true;
        } else if (id == R.id.menu_checkout) {
            Toast.makeText(this, "Already in checkout", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_profile) {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}