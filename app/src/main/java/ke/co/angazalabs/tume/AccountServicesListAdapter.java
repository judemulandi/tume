package ke.co.angazalabs.tume;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Service_Job;

public class AccountServicesListAdapter extends RecyclerView.Adapter<ServiceViewHolder> implements Filterable {
    private Context context;
    private ArrayList<Service> listServices;
    private ArrayList<Service> mArrayList;

    private DatabaseHelper db;

    private ArrayList<Job> jobs = new ArrayList<>();
    boolean[] selectedJob;
    ArrayList<Integer> jobList = new ArrayList<>();
    ArrayList<Service_Job> serviceJobList = new ArrayList<>();
    int frag= 0;

    // if checkedPosition = -1, there is no default selection
    // if checkedPosition = 0, 1st item is selected by default
    private int checkedPosition = 0;
    private OnItemsClickListener listener;
    public AccountServicesListAdapter(Context context, ArrayList<Service> listServices) {
        this.context = context;
        this.listServices = listServices;
        this.mArrayList = listServices;
        db = new DatabaseHelper(context);
        jobs = db.getJobs();
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.service_list_layout, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        final Service service = listServices.get(position);
        holder.service_name.setText(service.getService());
        holder.service_price.setText(service.getPrice().toString());


        holder.service_image.setVisibility(service.isChecked() ? View.VISIBLE : View.GONE);


        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        service.setChecked(!service.isChecked());
                        holder.service_image.setVisibility(service.isChecked() ? View.VISIBLE : View.GONE);
                        //notifyItemChanged(checkedPosition);
                        if(listener != null)
                            listener.onItemClick(service);
                    }
                }
        );
    }

    public interface OnItemsClickListener{
        void onItemClick(Service service);
    }


    private void updateTotal(final Service service){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.fragment_account_services, null);
        final TextView totalField = (TextView) subView.findViewById(R.id.total);
        totalField.setText("10.00 Kshs");

    }

    @Override
    public int getItemCount() {
        return listServices.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {

                String charString = charSequence.toString();

                if (charString.isEmpty()) {
                    listServices = mArrayList;
                } else {

                    ArrayList<Service> filteredList = new ArrayList<>();

                    for (Service service : mArrayList) {

                        if (service.getService().toLowerCase().contains(charString)) {

                            filteredList.add(service);
                        }
                    }

                    listServices = filteredList;
                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = listServices;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                listServices = (ArrayList<Service>) filterResults.values;
                notifyDataSetChanged();
            }
        };
    }

    public ArrayList<Service> getSelected(){
        ArrayList<Service> selected = new ArrayList<>();
        for(int i = 0; i < listServices.size(); i++){
          if(listServices.get(i).isChecked())
              selected.add(listServices.get(i));
        }
        return selected;
    }

    public void setWhenClickListener(OnItemsClickListener listener){
        this.listener = listener;
    }



}
