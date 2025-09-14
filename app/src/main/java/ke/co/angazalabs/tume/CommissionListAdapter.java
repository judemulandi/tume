package ke.co.angazalabs.tume;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Service_Job;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;


public class CommissionListAdapter   extends RecyclerView.Adapter<CommissionViewHolder> {
    private Context context;
    private ArrayList<Trans_Sub_Header> listServices;

    private DatabaseHelper db;

    public CommissionListAdapter(Context context, ArrayList<Trans_Sub_Header> listServices) {
        this.context = context;
        this.listServices = listServices;
        db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public CommissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.commission_list_layout, parent, false);
        return new CommissionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommissionViewHolder holder, int position) {
        final Trans_Sub_Header trans_sub_header = listServices.get(position);
        holder.commission_name.setText(trans_sub_header.getService());
        holder.commission_price.setText(String.valueOf(trans_sub_header.getPrice()));
        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        updateCommissionDialog(trans_sub_header);
                    }
                }
        );
    }

    public void updateCommissionDialog(Trans_Sub_Header trans_sub_header){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.add_commission_layout2, null);
        final TextView jobField1 = (TextView)subView.findViewById(R.id.commission2_job1);
        final Spinner employeeField1 = (Spinner)subView.findViewById(R.id.employee_job1);
        final TextView jobField2 = (TextView)subView.findViewById(R.id.commission2_job2);
        final Spinner employeeField2 = (Spinner)subView.findViewById(R.id.employee_job2);
        final String[] employee1 = new String[1];
        final String[] employee2 = new String[1];
        ArrayList<Service_Job> service_jobs = db.getServiceJobs(trans_sub_header.getServiceid());
        if(service_jobs.size() > 0) {
            ArrayList<Emp_Job> emp_jobs = db.getJobEmps(service_jobs.get(0).getJobid());

            if(emp_jobs.size() == 0){
                Toast.makeText(context, "No employee(s) defined for job! ", Toast.LENGTH_LONG).show();
                return;
            }

            jobField1.setText(db.getJob(service_jobs.get(0).getJobid()).getJob());
            ArrayList<Employee> employees1 = db.getEmployees(emp_jobs);
            if (employees1.size() > 0) {
                List<String> _employeesList = new ArrayList<String>();

                for (Employee emp : employees1) {
                    _employeesList.add(emp.getFname() + "-EN" + emp.get_id());
                }

                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(context,
                        android.R.layout.simple_spinner_item,
                        _employeesList);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                employeeField1.setAdapter(dataAdapter);
                employeeField1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                        employee1[0] = adapterView.getItemAtPosition(position).toString();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                        employee1[0] = adapterView.getItemAtPosition(1).toString();
                    }
                });
            }

            if (service_jobs.size() > 1) {
                jobField2.setVisibility(View.VISIBLE);
                jobField2.setText(db.getJob(service_jobs.get(1).getJobid()).getJob());
                employeeField2.setVisibility(View.VISIBLE);
                ArrayList<Employee> employees2 = db.getEmployees(db.getJobEmps(service_jobs.get(1).getJobid()));
                if (employees2 != null && employees2.size() > 0) {
                    List<String> _employeesList2 = new ArrayList<String>();

                    for (Employee emp : employees2) {
                        _employeesList2.add(emp.getFname() + "-EN" + emp.get_id());
                    }

                    ArrayAdapter<String> dataAdapter2 = new ArrayAdapter<String>(context,
                            android.R.layout.simple_spinner_item,
                            _employeesList2);
                    dataAdapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    employeeField2.setAdapter(dataAdapter2);
                    employeeField2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                                                 @Override
                                                                 public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                                                                     employee2[0] = adapterView.getItemAtPosition(position).toString();
                                                                 }

                                                                 @Override
                                                                 public void onNothingSelected(AdapterView<?> adapterView) {

                                                                 }
                                                             }

                    );
                }

            }

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle(trans_sub_header.getService() + " Commission");
            builder.setView(subView);
            builder.create();

            builder.setPositiveButton("ADD COMMISSION", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (employee1[0].length() > 0) {
                        long empid1 = Long.valueOf(
                                employee1[0].substring(employee1[0].lastIndexOf('N') + 1, employee1[0].length()));
                        double commission = service_jobs.get(0).getCommission() / Double.valueOf(100) * trans_sub_header.getPrice();
                        db.addTransactionDetail(new Trans_Detail(0, trans_sub_header.get_id(), trans_sub_header.getServiceid(),
                                trans_sub_header.getService(), trans_sub_header.getPrice(), empid1, service_jobs.get(0).getJobid(),
                                commission, System.currentTimeMillis(), employee1[0], db.getJob(service_jobs.get(0).getJobid()).getJob()));
                    }

                    if (jobField2.getVisibility() == View.VISIBLE && employee2[0].length() > 0) {
                        long empid2 = Long.valueOf(
                                employee2[0].substring(employee2[0].lastIndexOf('N') + 1, employee2[0].length()));
                        double commission = service_jobs.get(1).getCommission() / Double.valueOf(100) * trans_sub_header.getPrice();
                        db.addTransactionDetail(new Trans_Detail(0, trans_sub_header.get_id(), trans_sub_header.getServiceid(),
                                trans_sub_header.getService(), trans_sub_header.getPrice(), empid2, service_jobs.get(1).getJobid(),
                                commission, System.currentTimeMillis(), employee2[0], db.getJob(service_jobs.get(1).getJobid()).getJob()));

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

    @Override
    public int getItemCount() {
        return listServices.size();
    }
}
