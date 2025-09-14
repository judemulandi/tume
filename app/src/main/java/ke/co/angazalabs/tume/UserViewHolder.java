package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class UserViewHolder extends RecyclerView.ViewHolder {
    public TextView username;
    public TextView role;

    public UserViewHolder(@NonNull View itemView) {
        super(itemView);
        username = (TextView) itemView.findViewById(R.id.info_user);
        role = (TextView) itemView.findViewById(R.id.info_user_role);
    }
}
