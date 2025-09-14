package ke.co.angazalabs.tume;

import android.content.DialogInterface;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Tip;
import ke.co.angazalabs.tume.entity.Trans_Header;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;
import ke.co.angazalabs.tume.entity.Trans_Tip;
import ke.co.angazalabs.tume.entity.Transaction;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link TransactionFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class TransactionFragment extends Fragment{

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerView;

    private TransactionListAdapter transactionListAdapter;
    private ArrayList<Service> services;
    private ArrayList<Transaction> transactions;
    TextView totalField;
    private DatabaseHelper db;
    long headerid;
    public TransactionFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment TransactionFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static TransactionFragment newInstance(String param1, String param2) {
        TransactionFragment fragment = new TransactionFragment();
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
        transactions = new ArrayList<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_transaction, container, false);

        totalField = (TextView) view.findViewById(R.id.total_transaction);
        recyclerView = view.findViewById(R.id.transactions_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));
        services = getArguments().getParcelableArrayList("services");
        if (services.size() > 0) {
            double service_total = 0.0;
            for (Service _service: services) {

                Transaction _transaction = new Transaction();

                _transaction.setTransaction_type(1);
                _transaction.setService_id(_service.get_id());
                _transaction.setService_name(_service.getService());
                _transaction.setService_description(_service.getDescription());
                _transaction.setService_price(_service.getPrice());
                _transaction.setService_active(_service.getActive());
                _transaction.setService_isChecked(_service.isChecked());

                transactions.add(_transaction);
                service_total = service_total + _service.getPrice();
            }
            totalField.setText(String.valueOf(service_total));

            recyclerView.setVisibility(View.VISIBLE);
            transactionListAdapter = new TransactionListAdapter(getContext(), transactions);

            transactionListAdapter.setWhenClickListener(new TransactionListAdapter.OnItemsClickListener() {
                @Override
                public void onItemClick(Transaction transaction) {
                    transactions.remove(transaction);
                    totalField.setText(String.valueOf(Double.valueOf(totalField.getText().toString()) -
                            (transaction.getTransaction_type() == 1 ? transaction.getService_price() : transaction.getTip_amount())));
                    transactionListAdapter.notifyDataSetChanged();
                }
            });
            recyclerView.setAdapter(transactionListAdapter);
        } else {
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No Services in the database. Start adding now", Toast.LENGTH_LONG).show();
        }


        Button tip = (Button) view.findViewById(R.id.tip);

        tip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addTipDialog();
            }
        });

        Button pay = (Button) view.findViewById(R.id.pay);

        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmPayDialog(view, totalField.getText().toString());
            }
        });


        return view;

    }

    public void addTipDialog(){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.add_tip_layout, null);
        final String[] employee = new String[1];
        final Spinner employeesSpinner = (Spinner) subView.findViewById(R.id.employees_spinner);

        ArrayList<Employee> employees =  db.getEmployees();
        if(employees.size() > 0) {
            List<String> _employeesList = new ArrayList<String>();

            for (Employee emp: employees) {
                _employeesList.add(emp.getFname() +"-EN"+emp.get_id());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getContext(),
                    android.R.layout.simple_spinner_item,
                    _employeesList);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            employeesSpinner.setAdapter(dataAdapter);
        }
        employeesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                employee[0] = adapterView.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        final EditText tipField = (EditText)subView.findViewById(R.id.add_tip);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add Tip");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("ADD TIP", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String tip = tipField.getText().toString();

                if(TextUtils.isEmpty(tip)){
                    Toast.makeText(getContext(), "Something went wrong. Check your input values", Toast.LENGTH_LONG).show();
                }
                else{
                    Transaction transaction = new Transaction();
                    transaction.setTransaction_type(2);
                    transaction.setTip_amount(Double.valueOf(tip));
                    transaction.setService_id(1);
                    transaction.setService_name(employee[0]);
                    transaction.setTip_emp_id(Long.valueOf(
                            employee[0].substring(employee[0].lastIndexOf('N')+1,employee[0].length())));
                    transactions.add(transaction);
                    dialog.dismiss();
                    totalField.setText(String.valueOf(Double.valueOf(totalField.getText().toString()) + transaction.getTip_amount()));
                    transactionListAdapter.notifyDataSetChanged();


                }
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

    public void confirmPayDialog(View view, String amount){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.confirm_pay_layout, null);
        final EditText payField = (EditText) subView.findViewById(R.id.pay_amount);
        payField.setText(amount);
        final EditText customerField = (EditText) subView.findViewById(R.id.pay_customer);
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Confirm Pay");
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("CONFIRM", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                final String confirmed_pay = payField.getText().toString();
                //confirmed pay cannot be less than pay
                if(Double.valueOf(confirmed_pay) < Double.valueOf(amount)){
                    Toast.makeText(getContext(), "Discount not allowed!", Toast.LENGTH_LONG).show();
                }else{
                    if(transactions.size() > 0){
                        String customer = customerField.getText().toString();
                        customer = customer.trim().length() > 0 ? customer.trim() : "walk-in";
                        headerid = db.addTransactionHeader(new Trans_Header(0,customer,
                                Double.valueOf(confirmed_pay),
                                Double.valueOf(confirmed_pay) - Double.valueOf(amount),
                                System.currentTimeMillis(),
                                0));

                        for (Transaction _transaction : transactions) {
                            if(_transaction.getTransaction_type() == 1){
                                Trans_Sub_Header sub_header = new Trans_Sub_Header(0,headerid, _transaction.getService_id(),
                                        _transaction.getService_name(), _transaction.getService_price(), System.currentTimeMillis(),0);
                                sub_header.setHeaderid(headerid);
                                 db.addTransactionSubHeader(sub_header);
                            }else{
                                Trans_Tip tip = new Trans_Tip(0,headerid, _transaction.getTip_amount(), _transaction.getTip_emp_id(), System.currentTimeMillis(),0);
                                db.addTransactionTip(tip);
                            }

                        }
                    }

                    //Fragment fragment = new ReceiptFragment();
                    Bundle bundle = new Bundle();
                    bundle.putParcelableArrayList("transactions",transactions);
                    bundle.putString("headerid",String.valueOf(headerid));
                    bundle.putString("total", amount);
                    bundle.putString("paid", payField.getText().toString());
                    //fragment.setArguments(bundle);
                    //FragmentManager fragmentManager = getParentFragmentManager();
                    //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
                    //dialogInterface.dismiss();
                    //Navigation.findNavController(view).navigate(R.id.action_receipt_dest,bundle);

                }

            }
        });

        builder.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Toast.makeText(getContext(), "Task cancelled", Toast.LENGTH_LONG).show();
            }
        });

        builder.setOnDismissListener(
                new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialogInterface) {
                        Bundle bundle = new Bundle();
                        bundle.putParcelableArrayList("transactions",transactions);
                        bundle.putString("headerid",String.valueOf(headerid));
                        bundle.putString("total", amount);
                        bundle.putString("paid", payField.getText().toString());
                        Navigation.findNavController(view).navigate(R.id.action_receipt_dest,bundle);
                    }
                }
        );

        builder.show();

    }

}