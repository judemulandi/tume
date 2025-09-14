package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ReceiptViewHolder extends RecyclerView.ViewHolder {

    public TextView receipt_name;
    public TextView receipt_price;

    public ReceiptViewHolder(@NonNull View itemView) {
        super(itemView);
        receipt_name = (TextView) itemView.findViewById(R.id.receipt_info);
        receipt_price = (TextView) itemView.findViewById(R.id.receipt_price);

    }
}
