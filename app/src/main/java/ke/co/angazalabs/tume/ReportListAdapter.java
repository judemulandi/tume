package ke.co.angazalabs.tume;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Report;

public class ReportListAdapter extends RecyclerView.Adapter<ReportViewHolder> {
    private Context context;
    private ArrayList<Report> listReports;
    private DatabaseHelper db;
    private boolean permisionsGranted = false;
    private ReportListAdapter.OnItemsClickListener listener;
    public ReportListAdapter(Context context, ArrayList<Report> listReports, boolean permisionsGranted) {
        this.context = context;
        this.listReports = listReports;
        db = new DatabaseHelper(context);
        this.permisionsGranted = permisionsGranted;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_list_layout, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        final Report report = listReports.get(position);
        holder.report_name.setText(report.getReport_name());
        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if(listener != null)
                            listener.onItemClick(report);

                    }
                }
        );
    }

    @Override
    public int getItemCount() {
        return listReports.size();
    }

    private void exportReport(){

    }

    public interface OnItemsClickListener{
        void onItemClick(Report report);
    }

    public void setWhenClickListener(ReportListAdapter.OnItemsClickListener listener){
        this.listener = listener;
    }

}
