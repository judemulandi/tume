package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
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
import java.util.Collections;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Job;

public class EmployeeFragment  extends Fragment {

    private RecyclerView recyclerView;
    private EmpListAdapter empListAdapter;
    private ArrayList<Employee> employees;
    private DatabaseHelper db;
    private ArrayList<Job> jobs = new ArrayList<>();
    boolean[] selectedJob;
    ArrayList<Integer> jobList = new ArrayList<>();
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DatabaseHelper(getContext());
        employees = db.getEmployees();
        jobs = db.getJobs();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_employee, container, false);

        recyclerView = view.findViewById(R.id.employees_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if (employees.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            empListAdapter = new EmpListAdapter(getContext(), employees);
            recyclerView.setAdapter(empListAdapter);
            //Toast.makeText(getContext(),"There is "+ employees.get(0).getFname() + "", Toast.LENGTH_LONG).show();
        } else {
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No employees in the database. Start adding now", Toast.LENGTH_LONG).show();
        }

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab_employee);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(EmployeeFragment.this.isVisible())
                    addEmployeeDialog();
                //Toast.makeText(getActivity(), "Second Fragment", Toast.LENGTH_LONG).show();
            }
        });

        return view;

    }

    public void addEmployeeDialog(){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.add_employee_layout, null);

        final EditText fnameField = (EditText)subView.findViewById(R.id.emp_first_name);
        final EditText lnameField = (EditText) subView.findViewById(R.id.emp_last_name);
        final EditText mobileField = (EditText) subView.findViewById(R.id.emp_mobile_no);

        final TextView jobsField = (TextView) subView.findViewById(R.id.emp_jobs);

        jobsField.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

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

        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.emp_active);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add new Employee");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("ADD EMPLOYEE", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String fname = fnameField.getText().toString();
                final String lname = lnameField.getText().toString();
                final String mobile = mobileField.getText().toString();
                final String jobs = jobsField.getText().toString();
                final int active = activeField.isChecked() ? 1 : 0;

                if(TextUtils.isEmpty(fname) || TextUtils.isEmpty(mobile) || TextUtils.isEmpty(jobs)){
                    Toast.makeText(getContext(), "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{
                    Employee emp = new Employee(0,fname,lname,mobile,System.currentTimeMillis(),active);
                    if(db.findEmployee(emp) != null){
                        Toast.makeText(getContext(), "Employee already exists!", Toast.LENGTH_LONG).show();
                    }else {
                        ArrayList<Emp_Job> emp_jobs = new ArrayList<>();
                        String[] _jobs = jobs.split(",");

                        for (int i = 0; i < _jobs.length; i++) {
                            Job _j = db.findJob(new Job(0, _jobs[i], "", 0));
                            if (_j != null)
                                emp_jobs.add(new Emp_Job(0, 0, _j.get_id(), 1));
                        }

                        db.addEmployee(emp, emp_jobs);
                    }
                    employees = db.getEmployees();
                    empListAdapter = new EmpListAdapter(getContext(), employees);
                    recyclerView.setAdapter(empListAdapter);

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
