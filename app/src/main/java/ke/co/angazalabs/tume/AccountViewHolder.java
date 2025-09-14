package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

public class AccountViewHolder  extends RecyclerView.ViewHolder {
    public TextView receipt_no;
    public TextView service_date;
    public CardView card_view;
    public ImageButton arrow_button;
    public LinearLayout hidden_view;
    public TextView total_service;

    public AccountViewHolder(@NonNull View itemView) {
        super(itemView);
        receipt_no = (TextView) itemView.findViewById(R.id.info_account_receipt);
        service_date = (TextView) itemView.findViewById(R.id.info_account_date);

        card_view = (CardView) itemView.findViewById(R.id.base_cardview);
        arrow_button = (ImageButton) itemView.findViewById(R.id.arrow_button);
        hidden_view = (LinearLayout) itemView.findViewById(R.id.hidden_view);
        total_service = (TextView) itemView.findViewById(R.id.account_total_service);
        //total_commission = (TextView) itemView.findViewById(R.id.info_commission_total);

    }
}
