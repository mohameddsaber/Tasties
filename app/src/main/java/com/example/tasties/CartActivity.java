package com.example.tasties;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import adapter.CartAdapter;
import model.CartItem;

public class CartActivity extends AppCompatActivity {
    private RecyclerView cartRecyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private TextView totalText;
    private CartManager cartManager;
    private TextView emptyCartMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar toolbar = findViewById(R.id.cartToolbar);
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize cart manager
        cartManager = CartManager.getInstance();

        cartRecyclerView = findViewById(R.id.cartRecyclerView);
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        totalText = findViewById(R.id.totalText);
        emptyCartMessage = findViewById(R.id.emptyCartMessage); // Add this to your XML

        // Get cart items from CartManager
        cartItems = cartManager.getCartItems();

        setupAdapter();
        setupCheckoutButton();
        updateUI();
    }

    private void setupAdapter() {
        adapter = new CartAdapter(this, cartItems,
                // Delete listener
                position -> {
                    cartManager.removeItem(position);
                    adapter.notifyItemRemoved(position);
                    updateUI();
                },
                // Quantity change listener
                () -> updateUI()
        );
        cartRecyclerView.setAdapter(adapter);
    }

    private void setupCheckoutButton() {
        Button checkoutBtn = findViewById(R.id.checkoutBtn);
        checkoutBtn.setOnClickListener(v -> {
            if (cartManager.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            intent.putExtra("CART_TOTAL", cartManager.getTotalPrice());
            startActivity(intent);
        });
    }

    private void updateUI() {
        updateTotal();
        updateEmptyState();
    }

    private void updateTotal() {
        totalText.setText("Total: $" + String.format("%.2f", cartManager.getTotalPrice()));
    }

    private void updateEmptyState() {
        if (cartManager.isEmpty()) {
            cartRecyclerView.setVisibility(android.view.View.GONE);
            if (emptyCartMessage != null) {
                emptyCartMessage.setVisibility(android.view.View.VISIBLE);
            }
        } else {
            cartRecyclerView.setVisibility(android.view.View.VISIBLE);
            if (emptyCartMessage != null) {
                emptyCartMessage.setVisibility(android.view.View.GONE);
            }
        }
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
            // Go back to menu
            Intent intent = new Intent(this, MenuActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_cart) {
            Toast.makeText(this, "Already in cart", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_checkout) {
            if (!cartManager.isEmpty()) {
                Intent intent = new Intent(this, CheckoutActivity.class);
                intent.putExtra("CART_TOTAL", cartManager.getTotalPrice());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.menu_profile) {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh UI when returning to cart
        adapter.notifyDataSetChanged();
        updateUI();
    }
}