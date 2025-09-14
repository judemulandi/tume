package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class TransactionViewHolder extends RecyclerView.ViewHolder {
    public TextView transaction_name;
    public TextView transaction_price;
    public ImageButton transaction_button;
    public ImageButton transaction_add;
    public ImageButton transaction_delete;
    public TextView transaction_quantity;

    public TransactionViewHolder(@NonNull View itemView) {
        super(itemView);
        transaction_name = (TextView) itemView.findViewById(R.id.transaction_info);
        transaction_price = (TextView) itemView.findViewById(R.id.transaction_price);
        transaction_button = (ImageButton) itemView.findViewById(R.id.transaction_button);
        transaction_add = (ImageButton) itemView.findViewById(R.id.transaction_add);
        transaction_delete = (ImageButton) itemView.findViewById(R.id.transaction_delete);
        transaction_quantity = (TextView) itemView.findViewById(R.id.transaction_quantity);
    }
}
