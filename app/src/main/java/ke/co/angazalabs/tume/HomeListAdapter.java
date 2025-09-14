package ke.co.angazalabs.tume;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Home;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Trans_Header;

public class HomeListAdapter extends RecyclerView.Adapter<HomeViewHolder> {

    private Context context;
    private ArrayList<Home> listHome;
    private DatabaseHelper db;
    private HomeListAdapter.OnItemsClickListener listener;

    public HomeListAdapter(Context context, ArrayList<Home> listHome) {
        this.context = context;
        this.listHome = listHome;
        db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public HomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.home_list_layout, parent, false);
        return new HomeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeViewHolder holder, int position) {
        final Home home = listHome.get(position);
        holder.card_name.setText(home.getCard_name());
        holder.card_summary.setText(home.getCard_summary());
        holder.card_img.setImageResource(home.getCard_image());
        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        //Fragment fragment = null;
                        //FragmentManager fragmentManager = ((FragmentActivity)context).getSupportFragmentManager();
                        if(listener != null)
                            listener.onItemClick(home);

                        //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();

                    }
                }
        );
    }

    public interface OnItemsClickListener{
        void onItemClick(Home home);
    }

    public void setWhenClickListener(HomeListAdapter.OnItemsClickListener listener){
        this.listener = listener;
    }

    @Override
    public int getItemCount() {
        return listHome.size();
    }
}
