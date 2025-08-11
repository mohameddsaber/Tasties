package adapter;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasties.R;

import java.util.List;

import model.CartItem;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private Context context;
    private List<CartItem> cartItems;
    private OnItemDeleteListener deleteListener;
    private OnQuantityChangeListener quantityChangeListener;

    public interface OnItemDeleteListener {
        void onItemDelete(int position);
    }

    public interface OnQuantityChangeListener {
        void onQuantityChanged();
    }

    public CartAdapter(Context context, List<CartItem> cartItems,
                       OnItemDeleteListener deleteListener,
                       OnQuantityChangeListener quantityChangeListener) {
        this.context = context;
        this.cartItems = cartItems;
        this.deleteListener = deleteListener;
        this.quantityChangeListener = quantityChangeListener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.cart_item, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        // Set name and image
        holder.itemName.setText(item.getName());
        holder.itemImage.setImageResource(item.getImageResId());

        // Spinner for quantity
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item,
                new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.quantitySpinner.setAdapter(adapter);

        // Set current quantity
        holder.quantitySpinner.setSelection(item.getQuantity() - 1);

        // Show current total price for this item
        updateItemPrice(holder, item);

        // Update total price when quantity changes
        holder.quantitySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                int quantity = (Integer) parent.getItemAtPosition(pos);
                item.setQuantity(quantity);
                updateItemPrice(holder, item);

                // Notify activity to update total
                if (quantityChangeListener != null) {
                    quantityChangeListener.onQuantityChanged();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Do nothing
            }
        });

        // Context menu for deletion
        holder.itemView.setOnCreateContextMenuListener((ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) -> {
            menu.setHeaderTitle("Options");
            MenuItem delete = menu.add("Delete");
            delete.setOnMenuItemClickListener(item1 -> {
                if (deleteListener != null) {
                    deleteListener.onItemDelete(holder.getAdapterPosition());
                }
                return true;
            });
        });
    }

    private void updateItemPrice(CartViewHolder holder, CartItem item) {
        double totalPrice = item.getPrice() * item.getQuantity();
        totalPrice = Math.round(totalPrice * 100.0) / 100.0;
        holder.itemPrice.setText("Price: $" + String.format("%.2f", totalPrice));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemPrice;
        Spinner quantitySpinner;
        ImageView itemImage;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemPrice = itemView.findViewById(R.id.itemPrice);
            quantitySpinner = itemView.findViewById(R.id.quantitySpinner);
            itemImage = itemView.findViewById(R.id.itemImage);
        }
    }
}