package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;

public class JobFragment extends Fragment {

    private RecyclerView recyclerView;

    private JobListAdapter jobListAdapter;
    private ArrayList<Job> jobs;

    private DatabaseHelper db;

    public static JobFragment newInstance(String param1, String param2) {
        JobFragment fragment = new JobFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Set adapter
        db = new DatabaseHelper(getContext());
        jobs = db.getJobs();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_job, container, false);

        recyclerView = view.findViewById(R.id.jobs_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if (jobs.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            jobListAdapter = new JobListAdapter(getContext(), jobs);
            recyclerView.setAdapter(jobListAdapter);
            //Toast.makeText(getContext(),"There is "+ jobs.get(0).getJob() + "", Toast.LENGTH_LONG).show();
        } else {
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No jobs in the database. Start adding now", Toast.LENGTH_LONG).show();
        }

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab_job);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(JobFragment.this.isVisible())
                    addJobDialog();
                //Toast.makeText(getActivity(), "Second Fragment", Toast.LENGTH_LONG).show();
            }
        });

        return view;
    }

    public void addJobDialog(){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.add_job_layout, null);

        final EditText jobField = (EditText)subView.findViewById(R.id.job_name);
        final EditText descField = (EditText)subView.findViewById(R.id.job_desc);
        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.job_active);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add new Job");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("ADD JOB", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String jobname = jobField.getText().toString();
                final String desc = descField.getText().toString();
                final int active = activeField.isChecked() ? 1 : 0;

                if(TextUtils.isEmpty(jobname)){
                    Toast.makeText(getContext(), "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{
                    Job job = new Job(0,jobname,desc,active);
                    if(db.findJob(job) != null){
                        Toast.makeText(getContext(), "Fail.Job "+jobname+" already exists!", Toast.LENGTH_LONG).show();
                    }else {
                        db.addJob(job);

                        jobs = db.getJobs();
                        jobListAdapter = new JobListAdapter(getContext(), jobs);
                        recyclerView.setAdapter(jobListAdapter);

                    }
                    dialog.dismiss();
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
