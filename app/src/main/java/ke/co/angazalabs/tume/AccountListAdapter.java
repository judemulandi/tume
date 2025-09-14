package ke.co.angazalabs.tume;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Tip;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.Trans_Header;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;

public class AccountListAdapter extends RecyclerView.Adapter<AccountViewHolder>{

    private Context context;
    private ArrayList<Trans_Header> listTransactions;
    private ArrayList<Trans_Header> mArrayList;
    private AccountListAdapter.OnItemsClickListener listener;
    private DatabaseHelper db;


    public AccountListAdapter(Context context, ArrayList<Trans_Header> listTransactions) {
        this.context = context;
        this.listTransactions = listTransactions;
        this.mArrayList = listTransactions;
        db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public AccountViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.account_list_layout, parent, false);
        return new AccountViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccountViewHolder holder, int position) {
        final Trans_Header trans_header = listTransactions.get(position);
        holder.receipt_no.setText("Receipt.No: "+trans_header.get_id());

        DateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
        Date res = new Date(trans_header.getCreated());
        holder.service_date.setText(String.valueOf(sdf.format(res)));


        DecimalFormat formatter = new DecimalFormat("#,###.00");
        //holder.total_commission.setText(formatter.format(db.getTotalCommission(trans_sub_header.get_id())));
        holder.total_service.setText("Paid: "+formatter.format(trans_header.getPaid()));
        holder.arrow_button.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // If the CardView is already expanded, set its visibility
                        //  to gone and change the expand less icon to expand more.
                        if (holder.hidden_view.getVisibility() == View.VISIBLE) {

                            // The transition of the hiddenView is carried out
                            //  by the TransitionManager class.
                            // Here we use an object of the AutoTransition
                            // Class to create a default transition.
                            TransitionManager.beginDelayedTransition(holder.card_view,
                                    new AutoTransition());
                            holder.hidden_view.setVisibility(View.GONE);
                            holder.arrow_button.setImageResource(R.drawable.ic_baseline_expand_more_24);
                        }

                        // If the CardView is not expanded, set its visibility
                        // to visible and change the expand more icon to expand less.
                        else {

                            TransitionManager.beginDelayedTransition(holder.card_view,
                                    new AutoTransition());
                            holder.hidden_view.setVisibility(View.VISIBLE);
                            holder.arrow_button.setImageResource(R.drawable.ic_baseline_expand_less_24);
                        }
                    }
                }
        );

        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        //Edit transaction
                        Void(trans_header);
                    }
                }
        );
    }

    private void Void(final Trans_Header trans_header){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("View Receipt.No - "+trans_header.get_id()+" ?");
        builder.create();

        builder.setPositiveButton("VIEW", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if(listener != null)
                            listener.onItemClick(trans_header);
                    }
                }
        );

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Toast.makeText(context, "Task cancelled", Toast.LENGTH_LONG).show();
                    }
                }
        );

        builder.show();

    }

    public interface OnItemsClickListener{
        void onItemClick(Trans_Header trans_header);
    }

    public void setWhenClickListener(OnItemsClickListener listener){
        this.listener = listener;
    }

    @Override
    public int getItemCount() {
        return listTransactions.size();
    }
}
