package ke.co.angazalabs.tume;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Job;

public class EmpListAdapter extends RecyclerView.Adapter<EmployeeViewHolder>{

    private Context context;
    private ArrayList<Employee> listEmployees;
    private ArrayList<Employee> mArrayList;

    private DatabaseHelper db;

    private ArrayList<Job> jobs = new ArrayList<>();
    boolean[] selectedJob;
    ArrayList<Integer> jobList = new ArrayList<>();

    ArrayList<Emp_Job> empJobList = new ArrayList<>();

    public EmpListAdapter(Context context, ArrayList<Employee> listEmployees) {
        this.context = context;
        this.listEmployees = listEmployees;
        this.mArrayList = listEmployees;
        db = new DatabaseHelper(context);
        jobs = db.getJobs();
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.emp_list_layout, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        final Employee employee = listEmployees.get(position);
        holder.employee_name.setText(employee.getFname() + "." + employee.getMobileno()+"-EN"+employee.get_id());
        String jobs = "";

        for (Emp_Job emp_job: db.getEmpJobs(employee.get_id())) {
            Job job = db.getJob(emp_job.getJobid());
            jobs = jobs + job.getJob() + ",";
        }
        if(jobs.trim().length()>0) {
            jobs = jobs.substring(0, jobs.length() - 1);
            holder.employee_jobs.setText(jobs);
        }

        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        editEmployeeDialog(employee);
                    }
                }
        );
    }

    @Override
    public int getItemCount() {
        return listEmployees.size();
    }

    private void editEmployeeDialog(final Employee employee){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.add_employee_layout, null);

        final EditText fnameField = (EditText)subView.findViewById(R.id.emp_first_name);
        final EditText lnameField = (EditText)subView.findViewById(R.id.emp_last_name);
        final EditText mobileField = (EditText) subView.findViewById(R.id.emp_mobile_no);
        final TextView jobsField = (TextView) subView.findViewById(R.id.emp_jobs);
        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.emp_active);

        if(employee != null){
            fnameField.setText(employee.getFname());
            lnameField.setText(employee.getLname());
            mobileField.setText(employee.getMobileno());
            ArrayList<Emp_Job> emp_jobs = db.getEmpJobs(employee.get_id());
            StringBuilder stringBuilder = new StringBuilder();
            for (int j = 0; j < emp_jobs.size(); j++) {
                stringBuilder.append(db.getJob(emp_jobs.get(j).getJobid()).getJob());
                if (j != emp_jobs.size() - 1) {
                    stringBuilder.append(", ");
                }
            }
            jobsField.setText(stringBuilder.toString());
            //get employee jobs
            empJobList = db.getEmpJobs(employee.get_id());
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



            activeField.setChecked(employee.getActive() == 1);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit employee");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("EDIT EMPLOYEE", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String fname = fnameField.getText().toString();
                final String lname = lnameField.getText().toString();
                final String mobile = mobileField.getText().toString();
                final String jobs = jobsField.getText().toString();
                final int active = activeField.isChecked() ? 1 : 0;

                if(TextUtils.isEmpty(mobile) || TextUtils.isEmpty(jobs)){
                    Toast.makeText(context, "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{
                    String[] jobsArray = jobs.split(",");
                    ArrayList<Emp_Job> emp_jobs = new ArrayList<>();
                    for (String job:jobsArray) {
                        emp_jobs.add(new Emp_Job(0,employee.get_id(),
                                db.findJob(new Job(0,job,"",1)).get_id(),1)
                        );
                    }
                    Employee _employee = new Employee(employee.get_id(),employee.getFname(), employee.getLname(),
                    employee.getMobileno(),System.currentTimeMillis(),employee.getActive());
                    db.updateEmployee(_employee,emp_jobs);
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
