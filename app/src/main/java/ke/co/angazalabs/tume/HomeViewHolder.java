package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class HomeViewHolder extends RecyclerView.ViewHolder {
    public ImageView card_img;
    public TextView card_name, card_summary;

    public HomeViewHolder(@NonNull View itemView) {
        super(itemView);
        card_img = (ImageView) itemView.findViewById(R.id.card_img);
        card_name = (TextView) itemView.findViewById(R.id.card_name);
        card_summary = (TextView) itemView.findViewById(R.id.card_summary);
    }
}
