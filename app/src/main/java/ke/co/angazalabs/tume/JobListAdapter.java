package ke.co.angazalabs.tume;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;

public class JobListAdapter extends RecyclerView.Adapter<JobViewHolder> {

    private Context context;
    private ArrayList<Job> listJobs;
    private ArrayList<Job> mArrayList;

    private DatabaseHelper db;

    public JobListAdapter(Context context, ArrayList<Job> listJobs) {
        this.context = context;
        this.listJobs = listJobs;
        this.mArrayList = listJobs;
        db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.job_list_layout, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        final Job job = listJobs.get(position);
        holder.job_name.setText(job.getJob());
        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        editJobDialog(job);
                    }
                }
        );
    }

    private void editJobDialog(final Job job){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.add_job_layout, null);

        final EditText jobField = (EditText)subView.findViewById(R.id.job_name);
        final EditText descField = (EditText)subView.findViewById(R.id.job_desc);
        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.job_active);

        if(job != null){
            jobField.setText(job.getJob());
            descField.setText(job.getDescription());
            activeField.setChecked(job.getActive() == 1);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit job");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("EDIT JOB", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String jobname = jobField.getText().toString();
                final String desc = descField.getText().toString();
                final int active = activeField.isChecked() ? 1 : 0;

                if(TextUtils.isEmpty(jobname)){
                    Toast.makeText(context, "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{
                    Job _job = new Job(job.get_id(),jobname,desc,active);
                    db.updateJob(_job);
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


    @Override
    public int getItemCount() {
        return listJobs.size();
    }
}
