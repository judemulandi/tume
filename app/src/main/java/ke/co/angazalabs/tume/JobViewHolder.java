package ke.co.angazalabs.tume;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;

import androidx.recyclerview.widget.RecyclerView;

public class JobViewHolder extends RecyclerView.ViewHolder {
    public TextView job_name;

    public JobViewHolder(@NonNull View itemView) {
        super(itemView);
        job_name = (TextView) itemView.findViewById(R.id.info_job);
    }
}
