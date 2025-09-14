package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CommissionViewHolder extends RecyclerView.ViewHolder {
    public TextView commission_name;
    public TextView commission_price;

    public CommissionViewHolder(@NonNull View itemView) {
        super(itemView);
        commission_name = (TextView) itemView.findViewById(R.id.commission_info);
        commission_price = (TextView) itemView.findViewById(R.id.commission_price);
    }
}
