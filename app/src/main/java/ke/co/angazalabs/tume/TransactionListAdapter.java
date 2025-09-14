package ke.co.angazalabs.tume;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Transaction;

public class TransactionListAdapter extends RecyclerView.Adapter<TransactionViewHolder> {
    private Context context;
    private ArrayList<Transaction> listTransactions;
    private TransactionListAdapter.OnItemsClickListener listener;

    public TransactionListAdapter(Context context, ArrayList<Transaction> listTransactions) {
        this.context = context;
        this.listTransactions = listTransactions;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.transaction_list_layout, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        final Transaction transaction = listTransactions.get(position);
        holder.transaction_name.setText(transaction.getService_name());
        if(transaction.getTransaction_type() == 1) {
            holder.transaction_price.setText(transaction.getService_price().toString());
        }else{
            holder.transaction_price.setText(transaction.getTip_amount().toString());
        }

        holder.transaction_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(listener != null)
                    listener.onItemClick(transaction);

            }
        });
    }

    @Override
    public int getItemCount() {
        return listTransactions.size();
    }

    public interface OnItemsClickListener{
        void onItemClick(Transaction transaction);
    }

    public void setWhenClickListener(TransactionListAdapter.OnItemsClickListener listener){
        this.listener = listener;
    }

}
