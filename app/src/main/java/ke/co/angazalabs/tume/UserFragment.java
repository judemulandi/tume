package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.User;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link UserFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class UserFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;
    private UserListAdapter userListAdapter;
    private ArrayList<User> users;
    private DatabaseHelper db;

    public UserFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment UserFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static UserFragment newInstance(String param1, String param2) {
        UserFragment fragment = new UserFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        db = new DatabaseHelper(getContext());
        users = db.getUsers();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user, container, false);
        recyclerView = view.findViewById(R.id.user_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if(users.size() > 0){
            recyclerView.setVisibility(View.VISIBLE);
            userListAdapter = new UserListAdapter(getContext(), users);
            recyclerView.setAdapter(userListAdapter);
        }else{
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No users in the database. Start adding now", Toast.LENGTH_LONG).show();
        }

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab_user);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(UserFragment.this.isVisible())
                    addUserDialog();
                //Toast.makeText(getActivity(), "Second Fragment", Toast.LENGTH_LONG).show();
            }
        });

        return view;
    }

    public void addUserDialog(){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.add_user_layout, null);

        final EditText usernameField =  (EditText) subView.findViewById(R.id.user_name);
        final EditText passwordField = (EditText) subView.findViewById(R.id.password);
        final EditText confirmField = (EditText) subView.findViewById(R.id.confirm_password);
        final Spinner rolesField = (Spinner) subView.findViewById(R.id.role);
        final SwitchCompat activeField = (SwitchCompat)subView.findViewById(R.id.user_active);

        ArrayAdapter<CharSequence> adapter=ArrayAdapter.createFromResource(getContext(), R.array.roles , android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_item);
        rolesField.setAdapter(adapter);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add new User");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("ADD USER", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        final String username = usernameField.getText().toString();
                        final String password = passwordField.getText().toString();
                        final String confirm = confirmField.getText().toString();
                        final int active = activeField.isChecked() ? 1 : 0;
                        final String role = rolesField.getSelectedItem().toString();

                        if(TextUtils.isEmpty(username) || TextUtils.isEmpty(password)
                                || TextUtils.isEmpty(confirm)){
                            Toast.makeText(getContext(), "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                        }else{
                            User user = db.findUser(username);
                            if(user == null){
                                if(!password.trim().equals(confirm.trim())){
                                    Toast.makeText(getContext(), "Password mismatch", Toast.LENGTH_LONG).show();
                                }else {
                                    user = new User(0, username, password, role, System.currentTimeMillis(), active);
                                    db.addUser(user);
                                }
                            }
                        }
                        users = db.getUsers();
                        userListAdapter = new UserListAdapter(getContext(), users);
                        recyclerView.setAdapter(userListAdapter);
                        dialog.dismiss();
                    }
                }
        );

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Toast.makeText(getContext(), "Task cancelled", Toast.LENGTH_LONG).show();
            }
        });

        builder.show();
    }


}