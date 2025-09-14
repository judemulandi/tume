package ke.co.angazalabs.tume;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import ke.co.angazalabs.tume.entity.Transaction;

public class ReceiptListAdapter  extends RecyclerView.Adapter<ReceiptViewHolder>{
    private Context context;
    private ArrayList<Transaction> listReceipts;


    public ReceiptListAdapter(Context context, ArrayList<Transaction> listReceipts) {
        this.context = context;
        this.listReceipts = listReceipts;
    }

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.receipt_list_layout, parent, false);
        return new ReceiptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        final Transaction transaction = listReceipts.get(position);
        holder.receipt_name.setText(transaction.getService_name());
        if(transaction.getTransaction_type() == 1){
            holder.receipt_price.setText(transaction.getService_price().toString());
        }else{
            holder.receipt_price.setText(transaction.getTip_amount().toString());
        }

    }

    @Override
    public int getItemCount() {
        return listReceipts.size();
    }
}
