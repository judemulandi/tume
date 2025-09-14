package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CommissionFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CommissionFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;

    private CommissionListAdapter commissionListAdapter;
    private ArrayList<Trans_Sub_Header> services;

    private DatabaseHelper db;

    public CommissionFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment TaskFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CommissionFragment newInstance(String param1, String param2) {
        CommissionFragment fragment = new CommissionFragment();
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
        //Set adapter
        db = new DatabaseHelper(getContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_commission, container, false);

        recyclerView = view.findViewById(R.id.commission_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));
        long headerid = Long.valueOf(getArguments().getString("headerid", "0"));

        services = db.getTransactionSummary(headerid);
        if (services.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            commissionListAdapter = new CommissionListAdapter(getContext(), services);
            recyclerView.setAdapter(commissionListAdapter);
        } else {
            recyclerView.setVisibility(View.GONE);
        }

        MaterialButton done = (MaterialButton) view.findViewById(R.id.btn_done);

        done.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        confirmDone(view);
                                    }
                                }

        );

        return view;
    }

    public void confirmDone(View view){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.confirm_done_layout, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Confirm Done");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                //Fragment fragment = new AccountFragment();
                //FragmentManager fragmentManager = getParentFragmentManager();
                //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
                Navigation.findNavController(view).navigate(R.id.action_commission_account_dest);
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