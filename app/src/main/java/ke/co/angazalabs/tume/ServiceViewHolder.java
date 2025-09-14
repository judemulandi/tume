package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;

public class ServiceViewHolder extends ViewHolder {
    public TextView service_name;
    public TextView service_price;
    public ImageView service_image;
    public ServiceViewHolder(@NonNull View itemView) {
        super(itemView);
        service_name = (TextView) itemView.findViewById(R.id.info_service);
        service_price = (TextView) itemView.findViewById(R.id.info_price);
        service_image = (ImageView)  itemView.findViewById(R.id.info_image);
    }
}
