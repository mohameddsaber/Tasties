package com.example.tasties;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasties.adapter.MenuAdapter;
import com.example.tasties.models.MenuItem; // Your custom MenuItem class
import model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class MenuActivity extends AppCompatActivity implements MenuAdapter.OnItemClickListener {

    private RecyclerView recyclerViewMenu;
    private MenuAdapter menuAdapter;
    private List<MenuItem> menuItems; // Using your custom MenuItem class
    private TextView tvWelcome;
    private Button btnLogout;
    private Button btnAllItems, btnBurgers, btnPizza, btnDrinks, btnDesserts;
    private String customerName;
    private int customerId;
    private CartManager cartManager;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize cart manager
        cartManager = CartManager.getInstance();

        // Get customer info from intent
        getCustomerInfo();

        // Initialize views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Load menu items
        loadMenuItems();

        // Set click listeners
        setClickListeners();
    }

    private void setupToolbar() {
        toolbar = findViewById(R.id.menuToolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
    }

    private void getCustomerInfo() {
        Intent intent = getIntent();
        customerId = intent.getIntExtra("customer_id", -1);
        customerName = intent.getStringExtra("customer_name");

        if (customerName == null) {
            customerName = "Guest";
        }
    }

    private void initViews() {
        recyclerViewMenu = findViewById(R.id.recyclerViewMenu);
        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        btnAllItems = findViewById(R.id.btnAllItems);
        btnBurgers = findViewById(R.id.btnBurgers);
        btnPizza = findViewById(R.id.btnPizza);
        btnDrinks = findViewById(R.id.btnDrinks);
        btnDesserts = findViewById(R.id.btnDesserts);

        // Set welcome message
        tvWelcome.setText("Welcome, " + customerName + "!");
    }

    private void setupRecyclerView() {
        recyclerViewMenu.setLayoutManager(new LinearLayoutManager(this));
        menuItems = new ArrayList<>();
        menuAdapter = new MenuAdapter(this, menuItems);
        menuAdapter.setOnItemClickListener(this);
        recyclerViewMenu.setAdapter(menuAdapter);
    }

    private List<MenuItem> allMenuItems; // Using your custom MenuItem class

    private void loadMenuItems() {
        allMenuItems = new ArrayList<>();

        // Burgers
        allMenuItems.add(new MenuItem(1, "Classic Burger", "Beef patty with lettuce, tomato, onion, and our special sauce", 12.99, R.drawable.classic_img, "Burgers"));
        allMenuItems.add(new MenuItem(2, "Cheese Burger", "Classic burger with melted cheddar cheese", 14.99, R.drawable.cheeseburger_img, "Burgers"));
        allMenuItems.add(new MenuItem(3, "BBQ Burger", "Grilled burger with BBQ sauce and crispy onions", 15.99, R.drawable.bbq_img, "Burgers"));

        // Pizza
        allMenuItems.add(new MenuItem(4, "Margherita Pizza", "Fresh tomato sauce, mozzarella, and basil", 18.99, R.drawable.margherita_img, "Pizza"));
        allMenuItems.add(new MenuItem(5, "Pepperoni Pizza", "Classic pepperoni with mozzarella cheese", 20.99, R.drawable.pepperoni_img, "Pizza"));
        allMenuItems.add(new MenuItem(6, "Supreme Pizza", "Loaded with pepperoni, sausage, peppers, and mushrooms", 24.99, R.drawable.supreme_img, "Pizza"));

        // Drinks
        allMenuItems.add(new MenuItem(7, "Coca Cola", "Refreshing cold Coca Cola", 2.99, R.drawable.coca_img, "Drinks"));
        allMenuItems.add(new MenuItem(8, "Fresh Orange Juice", "Freshly squeezed orange juice", 4.99, R.drawable.orange_juice_img, "Drinks"));
        allMenuItems.add(new MenuItem(9, "Iced Coffee", "Cold brew coffee with ice", 3.99, R.drawable.iced_coffee_img, "Drinks"));

        // Desserts
        allMenuItems.add(new MenuItem(10, "Chocolate Cake", "Rich chocolate cake with chocolate frosting", 6.99, R.drawable.chocolate_cake_img, "Desserts"));
        allMenuItems.add(new MenuItem(11, "Ice Cream Sundae", "Vanilla ice cream with chocolate sauce and cherry", 5.99, R.drawable.ice_cream_sundae, "Desserts"));

        menuItems.clear();
        menuItems.addAll(allMenuItems);
        menuAdapter.notifyDataSetChanged();
    }

    private void setClickListeners() {
        btnLogout.setOnClickListener(v -> {
            // Clear cart on logout
            cartManager.clearCart();
            Intent intent = new Intent(MenuActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Category filter buttons
        btnAllItems.setOnClickListener(v -> filterItems("All"));
        btnBurgers.setOnClickListener(v -> filterItems("Burgers"));
        btnPizza.setOnClickListener(v -> filterItems("Pizza"));
        btnDrinks.setOnClickListener(v -> filterItems("Drinks"));
        btnDesserts.setOnClickListener(v -> filterItems("Desserts"));
    }

    private void filterItems(String category) {
        resetCategoryButtons();

        List<MenuItem> filteredItems = new ArrayList<>();

        if (category.equals("All")) {
            btnAllItems.setBackgroundTintList(getColorStateList(android.R.color.holo_orange_dark));
            btnAllItems.setTextColor(getColor(android.R.color.white));
            filteredItems.addAll(allMenuItems);
        } else {
            for (MenuItem item : allMenuItems) {
                if (item.getCategory().equals(category)) {
                    filteredItems.add(item);
                }
            }

            Button selectedButton = getButtonByCategory(category);
            if (selectedButton != null) {
                selectedButton.setBackgroundTintList(getColorStateList(android.R.color.holo_orange_dark));
                selectedButton.setTextColor(getColor(android.R.color.white));
            }
        }

        menuAdapter.updateMenuItems(filteredItems);
    }

    private void resetCategoryButtons() {
        Button[] buttons = {btnAllItems, btnBurgers, btnPizza, btnDrinks, btnDesserts};
        for (Button button : buttons) {
            button.setBackgroundTintList(getColorStateList(android.R.color.darker_gray));
            button.setTextColor(getColor(android.R.color.black));
        }
    }

    private Button getButtonByCategory(String category) {
        switch (category) {
            case "Burgers": return btnBurgers;
            case "Pizza": return btnPizza;
            case "Drinks": return btnDrinks;
            case "Desserts": return btnDesserts;
            default: return btnAllItems;
        }
    }

    @Override
    public void onAddToCartClick(MenuItem item) { // Using your custom MenuItem class
        // Convert MenuItem to CartItem and add to cart
        CartItem cartItem = new CartItem(item.getName(), item.getImageResourceId(), item.getPrice());
        cartManager.addItem(cartItem);

        Toast.makeText(this, item.getName() + " added to cart!", Toast.LENGTH_SHORT).show();

        // Update options menu to show cart count
        invalidateOptionsMenu();
    }

    @Override
    public void onItemClick(MenuItem item) { // Using your custom MenuItem class
        Toast.makeText(this, "Clicked on " + item.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);

        // Update cart badge
        android.view.MenuItem cartMenuItem = menu.findItem(R.id.menu_cart); // Explicitly using Android's MenuItem
        if (cartMenuItem != null) {
            int cartCount = cartManager.getItemCount();
            if (cartCount > 0) {
                cartMenuItem.setTitle("Cart (" + cartCount + ")");
            } else {
                cartMenuItem.setTitle("Cart");
            }
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) { // Explicitly using Android's MenuItem
        int id = item.getItemId();

        if (id == R.id.menu_home) {
            // Already on menu/home
            Toast.makeText(this, "Already on menu", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_cart) {
            // Navigate to cart
            Intent intent = new Intent(MenuActivity.this, CartActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_checkout) {
            // Navigate directly to checkout if cart has items
            if (!cartManager.isEmpty()) {
                Intent intent = new Intent(MenuActivity.this, CheckoutActivity.class);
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
        // Refresh options menu when returning to this activity
        invalidateOptionsMenu();
    }
}