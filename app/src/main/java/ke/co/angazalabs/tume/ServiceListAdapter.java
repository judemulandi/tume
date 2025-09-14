package ke.co.angazalabs.tume;

import android.content.Context;
import android.content.DialogInterface;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Service_Job;

public class ServiceListAdapter extends RecyclerView.Adapter<ServiceViewHolder> implements Filterable {
    private Context context;
    private ArrayList<Service> listServices;
    private ArrayList<Service> mArrayList;

    private DatabaseHelper db;

    private ArrayList<Job> jobs = new ArrayList<>();
    boolean[] selectedJob;
    ArrayList<Integer> jobList = new ArrayList<>();
    ArrayList<Service_Job> serviceJobList = new ArrayList<>();
    int frag= 0;

    public ServiceListAdapter(Context context, ArrayList<Service> listServices) {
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
        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        editServiceDialog(service);
                    }
                }
        );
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

    private void editServiceDialog(final Service service){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.add_service_layout, null);

        final EditText serviceField = (EditText)subView.findViewById(R.id.service_name);
        final EditText priceField = (EditText)subView.findViewById(R.id.service_price);
        final Spinner descField = (Spinner) subView.findViewById(R.id.service_desc);
        final TextView jobsField = (TextView) subView.findViewById(R.id.service_jobs);
        ArrayAdapter<CharSequence> adapter=ArrayAdapter.createFromResource(context, R.array.products , android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_item);
        descField.setAdapter(adapter);

        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.service_active);

        if(service != null){
            serviceField.setText(service.getService());
            priceField.setText(service.getPrice().toString());
            descField.setSelection(adapter.getPosition(service.getDescription()));
            activeField.setChecked(service.getActive() == 1);
            ArrayList<Service_Job> service_jobs = db.getServiceJobs(service.get_id());
            StringBuilder stringBuilder = new StringBuilder();
            for (int j = 0; j < service_jobs.size(); j++) {
                stringBuilder.append(db.getJob(service_jobs.get(j).getJobid()).getJob());
                if (j != service_jobs.size() - 1) {
                    stringBuilder.append(", ");
                }
            }

            jobsField.setText(stringBuilder.toString());
            //get service jobs
            serviceJobList = db.getServiceJobs(service.get_id());

            jobsField.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(context);

                            // set title
                            builder.setTitle("Select Job(s)");

                            // set dialog non cancelable
                            builder.setCancelable(false);
                            String[] jobsArr = new String[jobs.size()];
                            int i = 0;
                            for (Job job:jobs) {
                                jobsArr[i] = job.getJob();
                                i++;
                            }
                            selectedJob = new boolean[jobsArr.length];
                            int j = 0;
                            for (Job job:jobs) {
                                if(jobsField.getText().toString().contains(job.getJob()))
                                    selectedJob[j] = true;
                                j++;
                            }

                            builder.setMultiChoiceItems(jobsArr, selectedJob, new DialogInterface.OnMultiChoiceClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i, boolean b) {
                                    // check condition
                                    if (b) {
                                        // when checkbox selected
                                        // Add position  in lang list
                                        jobList.add(i);
                                        // Sort array list
                                        Collections.sort(jobList);
                                    } else {
                                        // when checkbox unselected
                                        // Remove position from langList
                                        jobList.remove(Integer.valueOf(i));
                                    }
                                }
                            });

                            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    // Initialize string builder
                                    StringBuilder stringBuilder = new StringBuilder();
                                    // use for loop
                                    for (int j = 0; j < jobList.size(); j++) {
                                        // concat array value
                                        stringBuilder.append(jobsArr[jobList.get(j)]);
                                        // check condition
                                        if (j != jobList.size() - 1) {
                                            // When j value  not equal
                                            // to lang list size - 1
                                            // add comma
                                            stringBuilder.append(", ");
                                        }
                                    }
                                    // set text on textView
                                    jobsField.setText(stringBuilder.toString());
                                }
                            });

                            builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    // dismiss dialog
                                    dialogInterface.dismiss();
                                }
                            });
                            builder.setNeutralButton("Clear All", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    // use for loop
                                    for (int j = 0; j < selectedJob.length; j++) {
                                        // remove all selection
                                        selectedJob[j] = false;
                                        // clear language list
                                        jobList.clear();
                                        // clear text view value
                                        jobsField.setText("");
                                    }
                                }
                            });

                            builder.show();
                        }
                    });




        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit service");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("EDIT PRODUCT", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String servicename = serviceField.getText().toString();
                final String price = priceField.getText().toString();
                final String desc = descField.getSelectedItem().toString();
                final int active = activeField.isChecked() ? 1 : 0;
                final String jobs = jobsField.getText().toString();

                if(TextUtils.isEmpty(servicename)){
                    Toast.makeText(context, "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{

                    Service _service = db.findService(servicename);
                    String[] jobsArray = jobs.split(",");
                    ArrayList<Service_Job> service_jobs = new ArrayList<>();
                    for (String job:jobsArray) {

                        //Check duplicates
                        Service_Job s = new Service_Job(0,_service.get_id(),
                                db.findJob(new Job(0,job,"",1)).get_id(),1, 0.0);
                        if(service_jobs.contains(s) == false)
                            service_jobs.add(s);

                    }

                    db.updateService(_service, service_jobs);
                    dialog.cancel();
                    ServiceListAdapter.this.editCommissionDialog(_service);
                }
            }
        });

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Toast.makeText(context, "Task cancelled", Toast.LENGTH_LONG).show();
            }
        });

        builder.show();

    }

    private void editCommissionDialog(final Service service){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.add_commission_layout, null);

        final TextView serviceField = (TextView)subView.findViewById(R.id.commission_service_name);
        final TextView commField1 = (TextView)subView.findViewById(R.id.commission_job1);
        final TextView commField2 = (TextView)subView.findViewById(R.id.commission_job2);

        final EditText commFieldVal1 = (EditText)subView.findViewById(R.id.commission_job1_value);
        final EditText commFieldVal2 = (EditText)subView.findViewById(R.id.commission_job2_value);

        if(service != null){
            serviceField.setText(service.getService());

            ArrayList<Service_Job> _serviceJobList = db.getServiceJobs(service.get_id());

            if(_serviceJobList.size() > 0){
                commField1.setText(db.getJob(_serviceJobList.get(0).getJobid()).getJob());
                commFieldVal1.setText(String.valueOf(_serviceJobList.get(0).getCommission()));

                if(_serviceJobList.size() > 1){
                    commField2.setText(db.getJob(_serviceJobList.get(1).getJobid()).getJob());
                    commFieldVal2.setText(String.valueOf(_serviceJobList.get(1).getCommission()));
                }else{
                    commField2.setVisibility(View.INVISIBLE);
                    commFieldVal2.setVisibility(View.INVISIBLE);
                }
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit commission %");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("EDIT COMMISSION", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String comm1 = commField1.getText().toString();
                final String comm2 = commField2.getText().toString();
                final String comm1val = commFieldVal1.getText().toString();
                final String comm2val = commFieldVal2.getText().toString();


                if(TextUtils.isEmpty(comm1)){
                    Toast.makeText(context, "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{

                    Job job1 = db.findJob(new Job(0,comm1,"",1));
                    Job job2 = db.findJob(new Job(0,comm2,"",1));

                    ArrayList<Service_Job> service_jobs = new ArrayList<>();
                    if(job1 != null)
                        service_jobs.add(new Service_Job(0,service.get_id(), job1.get_id(), 1, Double.valueOf(comm1val)));
                    if(job2 != null)
                        service_jobs.add(new Service_Job(0,service.get_id(), job2.get_id(), 1, Double.valueOf(comm2val)));

                    if(service_jobs.size() > 0)
                        db.updateServiceJobs(service_jobs,service.get_id());
                    dialog.dismiss();
                }
            }
        });

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Toast.makeText(context, "Task cancelled", Toast.LENGTH_LONG).show();
            }
        });

        builder.show();

    }



}
