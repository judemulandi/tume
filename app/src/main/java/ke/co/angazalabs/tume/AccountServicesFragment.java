package ke.co.angazalabs.tume;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Service;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AccountServicesFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AccountServicesFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;

    private AccountServicesListAdapter serviceListAdapter;
    private ArrayList<Service> services;

    private DatabaseHelper db;


    public AccountServicesFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AccountServicesFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AccountServicesFragment newInstance(String param1, String param2) {
        AccountServicesFragment fragment = new AccountServicesFragment();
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
        services = db.getServices();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_account_services, container, false);

        Button button = (Button) view.findViewById(R.id.checkout);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Fragment fragment = new TransactionFragment();
                if(serviceListAdapter.getSelected().size() >0) {
                    Bundle bundle = new Bundle();
                    bundle.putParcelableArrayList("services", serviceListAdapter.getSelected());
                    //fragment.setArguments(bundle);
                    //FragmentManager fragmentManager = getParentFragmentManager();
                    //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
                    Navigation.findNavController(view).navigate(R.id.action_transaction_dest, bundle);
                }else{
                    Toast.makeText(getContext(), "Select a service.", Toast.LENGTH_LONG).show();
                }
            }
        });

        TextView totalField = (TextView) view.findViewById(R.id.total);
        recyclerView = view.findViewById(R.id.account_services_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if (services.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            serviceListAdapter = new AccountServicesListAdapter(getContext(), services);
            serviceListAdapter.setWhenClickListener(new AccountServicesListAdapter.OnItemsClickListener() {
                @Override
                public void onItemClick(Service service) {
                    double total = Double.valueOf(totalField.getText().toString());
                    if(service.isChecked()){
                        total = total + service.getPrice();
                    }else{
                        total = total - service.getPrice();
                    }

                    totalField.setText(String.valueOf(total));
                }
            });
            recyclerView.setAdapter(serviceListAdapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No Services in the database. Start adding now", Toast.LENGTH_LONG).show();
        }


        return view;
    }
}