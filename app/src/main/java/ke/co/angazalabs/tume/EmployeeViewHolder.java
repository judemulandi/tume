package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class EmployeeViewHolder extends RecyclerView.ViewHolder {
    public TextView employee_name;
    public TextView employee_jobs;
    public EmployeeViewHolder(@NonNull View itemView) {
        super(itemView);
        employee_name = (TextView) itemView.findViewById(R.id.info_employee);
        employee_jobs = (TextView) itemView.findViewById(R.id.info_employeejobs);
    }
}
