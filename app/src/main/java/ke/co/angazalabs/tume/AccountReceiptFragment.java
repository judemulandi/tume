package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Tip;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.Trans_Header;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;
import ke.co.angazalabs.tume.entity.Transaction;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AccountReceiptFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AccountReceiptFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private DatabaseHelper db;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView serviceRecyclerView;
    private ReceiptListAdapter receiptListAdapter;
    private ArrayList<Transaction> transactions;

    private RecyclerView commissionRecyclerView;
    private ReceiptListAdapter commissionListAdapter;
    private ArrayList<Transaction> arrCommission;

    public AccountReceiptFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AccountReceiptFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AccountReceiptFragment newInstance(String param1, String param2) {
        AccountReceiptFragment fragment = new AccountReceiptFragment();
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
        View view = inflater.inflate(R.layout.fragment_account_receipt, container, false);

        long headerid = Long.valueOf(getArguments().getString("headerid", "0"));
        transactions = new ArrayList<>();
        Trans_Header header = db.getTransactionHeader(headerid);
        ArrayList<Trans_Sub_Header> services = db.getTransactionSummary(headerid);
        if (services.size() > 0) {
            for (Trans_Sub_Header sub_header: services) {
                transactions.add(new Transaction(
                        1,
                        sub_header.getServiceid(),
                        sub_header.getService(),
                        sub_header.getService(),
                        sub_header.getPrice(),
                        1,
                        true,
                        0,
                        0,
                        0,
                        0.00,
                        1,
                        System.currentTimeMillis()
                ));
            }
        }

        ArrayList<String[]> tips = db.getTransactionTip(headerid);
        if(tips.size() > 0){
            for(String[] str: tips){
                transactions.add(new Transaction(
                        2,
                        0,
                        str[4]+"-EN"+str[3],
                        "",
                        0.00,
                        1,
                        true,
                        Integer.parseInt(str[0]),
                        Integer.parseInt(str[1]),
                        Integer.parseInt(str[3]),
                        Double.valueOf(str[2]),
                        1,
                        System.currentTimeMillis()
                        )
                );
            }
        }
        serviceRecyclerView = view.findViewById(R.id.account_receipt_list);
        serviceRecyclerView.setHasFixedSize(true);
        serviceRecyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if(transactions.size() > 0){
            serviceRecyclerView.setVisibility(View.VISIBLE);
            receiptListAdapter = new ReceiptListAdapter(getContext(), transactions);
            serviceRecyclerView.setAdapter(receiptListAdapter);
        }else{
            serviceRecyclerView.setVisibility(View.GONE);
        }

        TextView receipt_date = (TextView) view.findViewById(R.id.account_receipt_date);

        DateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
        Date res = new Date(header.getCreated());
        receipt_date.setText("DATE: "+String.valueOf(sdf.format(res)));

        TextView receipt_no = (TextView) view.findViewById(R.id.account_receipt_no);
        receipt_no.setText("RECEIPT.NO: "+getArguments().getString("headerid", "0"));

        TextView receipt_total = (TextView) view.findViewById(R.id.account_receipt_total);
        receipt_total.setText(String.valueOf(header.getPaid() - header.getBalance()));

        TextView receipt_cash = (TextView) view.findViewById(R.id.account_receipt_cash);
        receipt_cash.setText(String.valueOf(header.getPaid()));

        TextView receipt_balance = (TextView) view.findViewById(R.id.account_receipt_balance);
        receipt_balance.setText(String.valueOf(header.getBalance()));


        arrCommission = new ArrayList<>();

        ArrayList<Trans_Detail> trans_details;

        for(Trans_Sub_Header sub_header: services){
            trans_details = db.getTransactionDetail(sub_header.get_id());
            for(Trans_Detail trans_detail: trans_details) {
                arrCommission.add(new Transaction(
                        1,
                        trans_detail.get_id(),
                        trans_detail.getEmployee(),
                        trans_detail.getEmployee(),
                        trans_detail.getCommission(),
                        1,
                        true,
                        0,
                        0,
                        0,
                        0.00,
                        1,
                        System.currentTimeMillis()
                ));
            }
        }

        commissionRecyclerView = view.findViewById(R.id.account_commission_list2);
        commissionRecyclerView.setHasFixedSize(true);
        commissionRecyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        if(arrCommission.size() > 0){
            commissionRecyclerView.setVisibility(View.VISIBLE);
            commissionListAdapter = new ReceiptListAdapter(getContext(), arrCommission);
            commissionRecyclerView.setAdapter(commissionListAdapter);
        }else{
            commissionRecyclerView.setVisibility(View.GONE);
        }


        FloatingActionButton fabPrint = (FloatingActionButton) view.findViewById(R.id.fabPrint);
        fabPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(AccountReceiptFragment.this.isVisible()) {
                    //View Services
                    //Fragment fragment = new AccountServicesFragment();
                    //FragmentManager fragmentManager = getParentFragmentManager();

                    //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();

                    //Navigation.findNavController(view).navigate(R.id.action_account_service_dest);

                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle("Print?");
                    //builder.setView(view);
                    builder.create();

                    builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    Intent intent = new Intent(getContext(),PinActivity.class);
                                    intent.putExtra("headerid",headerid);
                                    requestPinLauncher.launch(intent);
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
        });


        FloatingActionButton fabVoid = (FloatingActionButton) view.findViewById(R.id.fabVoid);
        fabVoid.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(AccountReceiptFragment.this.isVisible()) {
                    //View Services
                    //Fragment fragment = new AccountServicesFragment();
                    //FragmentManager fragmentManager = getParentFragmentManager();

                    //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();

                    //Navigation.findNavController(view).navigate(R.id.action_account_service_dest);

                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle("Void Receipt?");
                    //builder.setView(view);
                    builder.create();

                    builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    Intent intent = new Intent(getContext(),PinActivity.class);
                                    intent.putExtra("headerid",headerid);
                                    intent.putExtra("void", true);
                                    requestPinLauncher.launch(intent);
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
                                long headerid = result.getData().getIntExtra("headerid",0);
                                boolean _void = result.getData().getBooleanExtra("void", false);
                                if(headerid > 0 && _void){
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

                                }else{
                                    //print receipt
                                }

                                Navigation.findNavController(getView()).navigate(R.id.account_destination_back);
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