package ke.co.angazalabs.tume;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.dantsu.escposprinter.EscPosPrinter;
import com.dantsu.escposprinter.connection.usb.UsbConnection;
import com.dantsu.escposprinter.connection.usb.UsbPrintersConnections;
import com.dantsu.escposprinter.exceptions.EscPosConnectionException;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.entity.Transaction;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ReceiptFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ReceiptFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String ACTION_USB_PERMISSION = "ke.co.angazalabs.USB_PERMISSION";
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;
    private ReceiptListAdapter receiptListAdapter;
    private ArrayList<Transaction> transactions;

    private DatabaseHelper db;

    String business_name;
    String date;
    public ReceiptFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ReceiptFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ReceiptFragment newInstance(String param1, String param2) {
        ReceiptFragment fragment = new ReceiptFragment();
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
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_receipt, container, false);
        recyclerView = view.findViewById(R.id.receipt_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));
        transactions = getArguments().getParcelableArrayList("transactions");
        if(transactions.size() > 0){
            recyclerView.setVisibility(View.VISIBLE);
            receiptListAdapter = new ReceiptListAdapter(getContext(), transactions);
            recyclerView.setAdapter(receiptListAdapter);
        }else{
            recyclerView.setVisibility(View.GONE);
        }
        TextView receipt_header = (TextView) view.findViewById(R.id.receipt_header);

        Setting setting = db.getSetting("business_name");
        if (setting != null && setting.getValue().trim().length() > 0){
            business_name = setting.getValue();
            receipt_header.setText(business_name);
        }

        TextView receipt_date = (TextView) view.findViewById(R.id.receipt_date);

        String pattern = "dd/MM/yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        date = simpleDateFormat.format(new Date());
        receipt_date.setText("DATE: "+date);

        TextView receipt_no = (TextView) view.findViewById(R.id.receipt_no);
        receipt_no.setText("RECEIPT.NO: "+getArguments().getString("headerid", "0"));

        TextView receipt_total = (TextView) view.findViewById(R.id.receipt_total);
        receipt_total.setText(getArguments().getString("total", "0.00"));

        TextView receipt_cash = (TextView) view.findViewById(R.id.receipt_cash);
        receipt_cash.setText(getArguments().getString("paid", "0.00"));

        TextView receipt_balance = (TextView) view.findViewById(R.id.receipt_balance);
        receipt_balance.setText(String.valueOf(Double.valueOf(receipt_cash.getText().toString())
        - Double.valueOf(receipt_total.getText().toString())));

        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fabCommission);

        fab.setOnClickListener(new View.OnClickListener() {
                                   @Override
                                   public void onClick(View view) {
                                       //Fragment fragment = new CommissionFragment();
                                       //FragmentManager fragmentManager = getParentFragmentManager();
                                       Bundle bundle = new Bundle();
                                       bundle.putString("headerid",getArguments().getString("headerid", "0"));
                                       //fragment.setArguments(bundle);
                                       //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
                                       Navigation.findNavController(view).navigate(R.id.action_commission_dest,bundle);
                                   }
                               }

        );

        FloatingActionButton fab_print = (FloatingActionButton) view.findViewById(R.id.fabPrint);
        fab_print.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        printUsb();
                    }
                }
        );

        return view;

    }

    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if(ACTION_USB_PERMISSION.equals(action)){
                synchronized (this){
                    UsbManager usbManager = (UsbManager) getContext().getSystemService(Context.USB_SERVICE);
                    UsbDevice usbDevice = (UsbDevice) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    if(intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)){
                        if(usbManager != null && usbDevice != null){
                            //Print receipt
                            String _transactions="";
                            for (Transaction transaction: transactions) {
                                _transactions = _transactions+ "[R]" +transaction.getService_name()+"[L]"+transaction.getService_price()+"\n";
                            }

                            String balance = String.valueOf(Double.valueOf(getArguments().getString("cash", "0.00"))
                                    - Double.valueOf(getArguments().getString("paid", "0.00")));


                            try {
                                EscPosPrinter printer = new EscPosPrinter(new UsbConnection(usbManager, usbDevice),
                                        203,48f,32);

                                printer.printFormattedText(
                                        "[C]<font size='big'>" + business_name + "</font>\n"+
                                        "[C]<font size='big'>" + "RECEIPT.NO: "+getArguments().getString("headerid", "0") + "</font>\n"+
                                        "[C]<font size='big'>" + date + " </font>\n"+
                                        "[C]-------------------------------------\n"+
                                         _transactions+
                                        "[C]-------------------------------------\n"+
                                        "[R]Total (Kshs): [L]"+getArguments().getString("total", "0.00")+"\n"+
                                        "[C]-------------------------------------\n"+
                                        "[R]Cash: [L]"+getArguments().getString("paid", "0.00")+"\n"+
                                        "[R]Change: [L]"+balance+"\n"+
                                        "[C]-------------------------------------\n"+
                                        "[C]Thank You\n"
                                        );


                            } catch (Exception e) {
                                e.printStackTrace();
                            }


                        }
                    }
                }
            }
        }
    };

    public void printUsb(){
        UsbConnection usbConnection = UsbPrintersConnections.selectFirstConnected(getContext());
        UsbManager usbManager = (UsbManager) getContext().getSystemService(Context.USB_SERVICE);

        if(usbConnection != null && usbManager != null){
            PendingIntent permissionIntent = PendingIntent.getBroadcast(
                    getContext(),
                    0,
                    new Intent(ACTION_USB_PERMISSION),
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : 0
            );

            IntentFilter filter = new IntentFilter(ACTION_USB_PERMISSION);
            getContext().registerReceiver(this.usbReceiver, filter);
            usbManager.requestPermission(usbConnection.getDevice(), permissionIntent);
        }else{
            Toast.makeText(getContext(), "No printers found!", Toast.LENGTH_SHORT).show();
        }

    }

}