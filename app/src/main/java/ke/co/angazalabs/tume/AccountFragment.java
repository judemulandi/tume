package ke.co.angazalabs.tume;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.Trans_Header;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AccountFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AccountFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;

    private ArrayList<Trans_Header> transactions;

    private DatabaseHelper db;

    private AccountListAdapter accountListAdapter;

    public AccountFragment() {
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
    public static AccountFragment newInstance(String param1, String param2) {
        AccountFragment fragment = new AccountFragment();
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
        transactions = db.getDailyTransactionHeader();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_account, container, false);

        TextView active_month = (TextView) view.findViewById(R.id.active_month);

        Calendar cal=Calendar.getInstance();
        SimpleDateFormat month_date = new SimpleDateFormat("dd MMMM yyyy");
        String month_name = month_date.format(cal.getTime());

        active_month.setText(month_name);
        DecimalFormat formatter = new DecimalFormat("#,###.00");
        TextView total_collection = (TextView) view.findViewById(R.id.total_collection);
        double total = db.getTotalTransactionSubHeader();
        if(total > 0) {
            total_collection.setText(formatter.format(total));
        }else{
            total_collection.setText("0.00");
        }
        recyclerView = view.findViewById(R.id.transactions_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if (transactions.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            accountListAdapter = new AccountListAdapter(getContext(), transactions);

            accountListAdapter.setWhenClickListener(new AccountListAdapter.OnItemsClickListener() {
                @Override
                public void onItemClick(Trans_Header trans_header) {
                    //Intent intent = new Intent(getContext(),PinActivity.class);
                    //intent.putExtra("headerid",trans_header.get_id());
                    //requestPinLauncher.launch(intent);

                    Bundle bundle = new Bundle();
                    bundle.putString("headerid",String.valueOf(trans_header.get_id()));
                    Navigation.findNavController(view).navigate(R.id.account_receipt_destination,bundle);
                }
            });

            recyclerView.setAdapter(accountListAdapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No transactions in the database. Start adding now", Toast.LENGTH_LONG).show();
        }

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab_account);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(AccountFragment.this.isVisible()) {
                    //View Services
                    //Fragment fragment = new AccountServicesFragment();
                    //FragmentManager fragmentManager = getParentFragmentManager();

                    //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
                    long receipt_count = db.rowCount("TRANSACTION_HEADER");

                    if(receipt_count > 99){
                        Toast.makeText(getContext(), "Dear customer your trial period has expired! Contact tume@angazalabs.co.ke for a license.", Toast.LENGTH_SHORT).show();
                    }else {
                        Navigation.findNavController(view).navigate(R.id.action_account_service_dest);
                    }
                }
            }
        });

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
                                //String employee = result.getData().getStringExtra("employee");
                                //exportReport(datefrom, dateto, employee);
                                int headerid = result.getData().getIntExtra("headerid",0);
                                if(headerid > 0){
                                    //void receipt
                                    db.voidTransactionHeader(headerid);
                                    ArrayList<Trans_Sub_Header> sub_headers = db.getTransactionSummary(headerid);

                                    for(Trans_Sub_Header sub_header: sub_headers){
                                        db.voidTransactionSubHeader(sub_header.get_id());
                                        ArrayList<Trans_Detail> details = db.getTransactionDetail(sub_header.get_id());
                                        for (Trans_Detail detail: details){
                                            db.voidTransactionDetail(detail.get_id());
                                        }
                                    }

                                    db.voidTransactionTip(headerid);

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