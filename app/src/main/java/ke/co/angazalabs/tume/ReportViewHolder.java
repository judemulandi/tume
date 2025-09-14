package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ReportViewHolder extends RecyclerView.ViewHolder{
    public TextView report_name;
    public ReportViewHolder(@NonNull View itemView) {
        super(itemView);
        report_name = (TextView) itemView.findViewById(R.id.report_name);
    }
}
