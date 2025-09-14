package ke.co.angazalabs.tume;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.User;

public class UserListAdapter extends RecyclerView.Adapter<UserViewHolder> {
    private Context context;
    private ArrayList<User> listUsers;
    private DatabaseHelper db;

    public UserListAdapter(Context context, ArrayList<User> listUsers) {
        this.context = context;
        this.listUsers = listUsers;
        db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.user_list_layout, parent,false);

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        final User user = listUsers.get(position);
        holder.username.setText(user.getUsername());
        holder.role.setText(user.getRole());
        holder.itemView.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        editUserDialog(user);
                    }
                }
        );
    }

    private void editUserDialog(final User user){
        LayoutInflater inflater = LayoutInflater.from(context);
        View subView = inflater.inflate(R.layout.add_user_layout, null);

        final EditText usernameField =  (EditText) subView.findViewById(R.id.user_name);
        final EditText passwordField = (EditText) subView.findViewById(R.id.password);
        final EditText confirmField = (EditText) subView.findViewById(R.id.confirm_password);
        //final TextView rolesField = (TextView) subView.findViewById(R.id.role);
        final Spinner roleField = (Spinner) subView.findViewById(R.id.role);
        ArrayAdapter<CharSequence> adapter=ArrayAdapter.createFromResource(context, R.array.roles , android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_item);
        roleField.setAdapter(adapter);

        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.user_active);

        if(user != null){
            usernameField.setText(user.getUsername());
            roleField.setSelection(adapter.getPosition(user.getRole()));
            activeField.setChecked(user.getActive() == 1);
        }

    }

    @Override
    public int getItemCount() {
        return listUsers.size();
    }
}
