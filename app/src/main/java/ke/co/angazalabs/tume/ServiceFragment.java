package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Service_Job;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ServiceFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ServiceFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;

    private ServiceListAdapter serviceListAdapter;
    private ArrayList<Service> services;

    private DatabaseHelper db;
    private ArrayList<Job> jobs = new ArrayList<>();
    boolean[] selectedJob;
    ArrayList<Integer> jobList = new ArrayList<>();

    public ServiceFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ServiceFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ServiceFragment newInstance(String param1, String param2) {
        ServiceFragment fragment = new ServiceFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        //Set adapter
        db = new DatabaseHelper(getContext());
        services = db.getServices();
        jobs = db.getJobs();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_service, container, false);

        recyclerView = view.findViewById(R.id.services_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if (services.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            serviceListAdapter = new ServiceListAdapter(getContext(), services);
            recyclerView.setAdapter(serviceListAdapter);
            //Toast.makeText(getContext(),"There is "+ services.get(0).getService() + "", Toast.LENGTH_LONG).show();
        } else {
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No services in the database. Start adding now", Toast.LENGTH_LONG).show();
        }

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab_service);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(ServiceFragment.this.isVisible())
                  addServiceDialog();
                //Toast.makeText(getActivity(), "Second Fragment", Toast.LENGTH_LONG).show();
          }
        });

        return view;
    }

    public void addServiceDialog(){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.add_service_layout, null);

        final EditText serviceField = (EditText)subView.findViewById(R.id.service_name);
        final EditText priceField = (EditText)subView.findViewById(R.id.service_price);
        final Spinner descField = (Spinner) subView.findViewById(R.id.service_desc);
        final TextView jobsField = (TextView) subView.findViewById(R.id.service_jobs);

        ArrayAdapter<CharSequence> adapter=ArrayAdapter.createFromResource(getContext(), R.array.products , android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_item);
        descField.setAdapter(adapter);

        jobsField.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

                        // set title
                        builder.setTitle("Select Role(s)");

                        // set dialog non cancelable
                        builder.setCancelable(false);
                        String[] jobsArr = new String[jobs.size()];
                        int i = 0;
                        for (Job job:jobs) {
                            jobsArr[i] = job.getJob();
                            i++;
                        }
                        selectedJob = new boolean[jobsArr.length];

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


        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.service_active);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add a Product");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("ADD PRODUCT", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String servicename = serviceField.getText().toString();
                final String price = priceField.getText().toString();
                final String desc = descField.getSelectedItem().toString();
                final int active = activeField.isChecked() ? 1 : 0;
                final String jobs = jobsField.getText().toString();

                if(TextUtils.isEmpty(servicename)){
                    Toast.makeText(getContext(), "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{
                    Service service = db.findService(servicename);
                    if(service == null) {
                        service = new Service(0, servicename, desc, Double.parseDouble(price), active);
                        ArrayList<Service_Job> service_jobs = new ArrayList<>();
                        String[] _jobs = jobs.split(",");

                        for (int i = 0; i < _jobs.length; i++) {
                            Job _j = db.findJob(new Job(0, _jobs[i], "", 0));
                            if (_j != null) {
                                //Check duplicates
                                Service_Job s = new Service_Job(0, 0, _j.get_id(), 1, 0.0);
                                if(service_jobs.contains(s) == false)
                                    service_jobs.add(s);
                            }
                        }

                        long service_id = db.addService(service, service_jobs);
                        dialog.dismiss();
                        if(jobs.length() > 0) {
                            service.set_id(service_id);
                            ServiceFragment.this.addCommissionDialog(service);
                        }
                        services = db.getServices();

                        serviceListAdapter = new ServiceListAdapter(getContext(), services);
                        recyclerView.setAdapter(serviceListAdapter);

                    }else{
                        Toast.makeText(getContext(), "Fail.Service "+servicename+" is already exists!" , Toast.LENGTH_LONG).show();
                        dialog.dismiss();
                    }
                }
            }
        });

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Toast.makeText(getContext(), "Task cancelled", Toast.LENGTH_LONG).show();
            }
        });

        builder.show();
    }

    private void addCommissionDialog(final Service service){
        LayoutInflater inflater = LayoutInflater.from(getContext());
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
                if(_serviceJobList.get(0).getCommission() > 0)
                    commFieldVal1.setText(String.valueOf(_serviceJobList.get(0).getCommission()));

                if(_serviceJobList.size() > 1){
                    commField2.setText(db.getJob(_serviceJobList.get(1).getJobid()).getJob());
                    if(_serviceJobList.get(1).getCommission() > 0)
                        commFieldVal2.setText(String.valueOf(_serviceJobList.get(2).getCommission()));
                }else{
                    commField2.setVisibility(View.INVISIBLE);
                    commFieldVal2.setVisibility(View.INVISIBLE);
                }
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add commission %");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("ADD COMMISSION", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String comm1 = commField1.getText().toString();
                final String comm2 = commField2.getText().toString();
                final String comm1val = commFieldVal1.getText().toString();
                final String comm2val = commFieldVal2.getText().toString();
                double total = 0.0;

                if(TextUtils.isEmpty(comm1)){
                    Toast.makeText(getContext(), "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{

                    total = Double.valueOf(comm1val) + (commField2.getVisibility() == View.VISIBLE ? Double.valueOf(comm2val) : 0.0);

                    if(total >= 100){
                        Toast.makeText(getContext(), "Total commission cannot be more than 100%", Toast.LENGTH_LONG).show();
                        dialog.cancel();
                    }else {

                        Job job1 = db.findJob(new Job(0, comm1, "", 1));
                        Job job2 = db.findJob(new Job(0, comm2, "", 1));

                        ArrayList<Service_Job> service_jobs = new ArrayList<>();
                        if (job1 != null) {
                            service_jobs.add(new Service_Job(0, service.get_id(), job1.get_id(), 1, Double.valueOf(comm1val)));
                        }

                        if (job2 != null && commField2.getVisibility() != View.INVISIBLE) {
                            service_jobs.add(new Service_Job(0, service.get_id(), job2.get_id(), 1, Double.valueOf(comm2val)));
                        }

                        if (service_jobs.size() > 0)
                            db.updateServiceJobs(service_jobs, service.get_id());
                        dialog.dismiss();
                    }
                }
            }
        });

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Toast.makeText(getContext(), "Task cancelled", Toast.LENGTH_LONG).show();
            }
        });

        builder.show();

    }


}