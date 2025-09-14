package ke.co.angazalabs.tume;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.Navigator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Locale;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Home;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;

    private HomeListAdapter homeListAdapter;

    private DatabaseHelper db;

    private String pin;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ArrayList<Home> homeList;

    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment HomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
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
        DecimalFormat formatter = new DecimalFormat("#,###.00");
        double total = db.getTotalTransactionSubHeader();

        homeList = new ArrayList<>();
        homeList.add(new Home(1,"Sales", (total > 0 ? formatter.format(total): "0.00")+" Kshs",R.drawable.database));
        homeList.add(new Home(2,"Roles", String.valueOf(db.rowCount("JOBS")), R.drawable.spanner));
        homeList.add(new Home(3,"Products",String.valueOf(db.rowCount("SERVICES")),R.drawable.service));
        homeList.add(new Home(4,"Employees",String.valueOf(db.rowCount("EMPLOYEES")), R.drawable.user));
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.home_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        recyclerView.setVisibility(View.VISIBLE);
        homeListAdapter = new HomeListAdapter(getContext(), homeList);

        homeListAdapter.setWhenClickListener(
                new HomeListAdapter.OnItemsClickListener() {
                    @Override
                    public void onItemClick(Home home) {
                        if (home.getCard_id() == 1) {
                            Navigation.findNavController(getView()).navigate(R.id.action_account_dest);
                        }
                        else if (home.getCard_id() == 3) {
                            Navigation.findNavController(getView()).navigate(R.id.action_service_dest);
                        } else if (home.getCard_id() == 2){
                            Navigation.findNavController(getView()).navigate(R.id.action_job_dest);
                        } else if (home.getCard_id() == 4){
                            Navigation.findNavController(getView()).navigate(R.id.action_employee_dest);
                        }
                        else{
                            Intent intent = new Intent(getContext(),PinActivity.class);
                            intent.putExtra("card",home.getCard_name().toLowerCase(Locale.ROOT));
                            Setting setting = db.getSetting("pin");
                            if (setting != null)
                                pin = setting.getValue();
                            intent.putExtra("pin", pin);

                            requestPinLauncher.launch(intent);
                        }


                    }
                }
        );

        recyclerView.setAdapter(homeListAdapter);

        //FloatingActionButton fab = (FloatingActionButton) getActivity().findViewById(R.id.fab);

        //fab.setVisibility(View.GONE);

        return view;

    }

    private ActivityResultLauncher<Intent> requestPinLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            if(result.getResultCode() == 100){
                                //String datefrom = result.getData().getStringExtra("datefrom");
                                //String dateto = result.getData().getStringExtra("dateto");
                                String card = result.getData().getStringExtra("card");
                                if (card.equals("services")) {
                                    Navigation.findNavController(getView()).navigate(R.id.action_service_dest);
                                } else if (card.equals("roles")){
                                    Navigation.findNavController(getView()).navigate(R.id.action_job_dest);
                                } else if (card.equals("employees")){
                                    Navigation.findNavController(getView()).navigate(R.id.action_employee_dest);
                                }

                            }
                            if(result.getResultCode() == 200){
                                Toast.makeText(getContext(), "Cancelled", Toast.LENGTH_SHORT).show();
                            }
                            if(result.getResultCode() == 300){
                                Toast.makeText(getContext(), "Wrong PIN", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });



}