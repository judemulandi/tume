package ke.co.angazalabs.tume;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Home;
import ke.co.angazalabs.tume.entity.Report;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.pdf.PDFUtility;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ReportFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ReportFragment extends Fragment implements PDFUtility.OnDocumentClose {

    private ArrayList<String> permissionsList;
    private boolean permissionsGranted = false;
    private String[] permissionStr = {Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    private DatabaseHelper db;
    int permissionsCount = 0;

    ActivityResultLauncher<String[]> permissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    new ActivityResultCallback<Map<String, Boolean>>() {
                        @Override
                        public void onActivityResult(Map<String, Boolean> result) {
                            ArrayList<Boolean> list = new ArrayList<>(result.values());
                            permissionsList = new ArrayList<>();
                            permissionsCount = 0;
                            for(int i = 0; i < list.size(); i++){
                                if(shouldShowRequestPermissionRationale(permissionStr[i])){
                                    permissionsList.add(permissionStr[i]);
                                }else if(!hasPermission(permissionStr[i])){
                                    permissionsCount++;
                                }
                            }

                            if(permissionsList.size() > 0){
                                askForPermissions(permissionsList);
                            }else if(permissionsCount > 0){
                                showPermissionDialog();
                            }else{
                                //All permissions granted
                                permissionsGranted = true;
                            }

                        }
                    }

            );

    private RecyclerView recyclerView;

    private ReportListAdapter reportListAdapter;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ArrayList<Report> reportList;

    public ReportFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ReportFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ReportFragment newInstance(String param1, String param2) {
        ReportFragment fragment = new ReportFragment();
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
        if(!checkPermission()){
            permissionsList =  new ArrayList<>();
            permissionsList.addAll(Arrays.asList(permissionStr));
            askForPermissions(permissionsList);
        }else{
            permissionsGranted = true;
        }

        reportList = new ArrayList<>();
        reportList.add(new Report("Commission Statement", 1));
        reportList.add(new Report("Commission Summary", 2));
        reportList.add(new Report("Income Statement", 3));
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_report, container, false);

        recyclerView = view.findViewById(R.id.reports_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        recyclerView.setVisibility(View.VISIBLE);
        reportListAdapter = new ReportListAdapter(getContext(), reportList, permissionsGranted);

        reportListAdapter.setWhenClickListener(
                new ReportListAdapter.OnItemsClickListener() {
                    @Override
                    public void onItemClick(Report report) {
                        generateReport(report);
                    }
                }
        );

        recyclerView.setAdapter(reportListAdapter);
        return view;
    }

    private void generateReport(final Report report){
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View subView = inflater.inflate(R.layout.select_report_layout, null) ;

        final EditText dateFrom = (EditText) subView.findViewById(R.id.report_dateFrom);
        final EditText dateTo = (EditText) subView.findViewById(R.id.report_dateTo);
        final String[] employee = new String[1];
        dateFrom.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        final Calendar c = Calendar.getInstance();
                        int mYear = c.get(Calendar.YEAR);
                        int mMonth = c.get(Calendar.MONTH);
                        int mDay = c.get(Calendar.DAY_OF_MONTH);
                        DatePickerDialog dateFromPickerDialog;
                        dateFromPickerDialog = new DatePickerDialog(getContext(),
                                new DatePickerDialog.OnDateSetListener() {
                                    @Override
                                    public void onDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
                                        dateFrom.setText(dayOfMonth +"/"+ (monthOfYear + 1) +"/"+ year);
                                    }
                                }, mYear, mMonth, mDay
                        );
                        dateFromPickerDialog.show();
                    }
                }
        );

        dateTo.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        final Calendar c = Calendar.getInstance();
                        int mYear = c.get(Calendar.YEAR);
                        int mMonth = c.get(Calendar.MONTH);
                        int mDay = c.get(Calendar.DAY_OF_MONTH);
                        DatePickerDialog dateToPickerDialog;
                        dateToPickerDialog = new DatePickerDialog(getContext(),
                                new DatePickerDialog.OnDateSetListener() {
                                    @Override
                                    public void onDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
                                        dateTo.setText(dayOfMonth +"/"+ (monthOfYear + 1) +"/"+ year);
                                    }
                                }, mYear, mMonth, mDay
                        );
                        dateToPickerDialog.show();
                    }
                }
        );

        final Spinner reportsSpinner = (Spinner) subView.findViewById(R.id.report_employees);
        if(report.getReport_id() == 1) {
            ArrayList<Employee> employees = db.getEmployees();

            if(employees.size() == 0){
                Toast.makeText(getContext(), "No employees found.Start adding now", Toast.LENGTH_SHORT).show();
                return;
            }

            if (employees.size() > 0) {
                List<String> _employeesList = new ArrayList<String>();

                for (Employee emp : employees) {
                    _employeesList.add(emp.getFname() + "-EN" + emp.get_id());
                }

                ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(getContext(),
                        android.R.layout.simple_spinner_item,
                        _employeesList);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                reportsSpinner.setAdapter(dataAdapter);
                reportsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                                             @Override
                                                             public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                                                                 employee[0] = adapterView.getItemAtPosition(position).toString();
                                                             }

                                                             @Override
                                                             public void onNothingSelected(AdapterView<?> adapterView) {
                                                                 employee[0] = adapterView.getItemAtPosition(1).toString();
                                                             }
                                                         }

                );
            }
        }else{
            reportsSpinner.setVisibility(View.GONE);
        }
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle(report.getReport_name());
        builder.setView(subView);
        builder.create();

        builder.setPositiveButton("PRINT", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Intent intent = new Intent(getContext(),PinActivity.class);
                intent.putExtra("datefrom", dateFrom.getText().toString());
                intent.putExtra("dateto",dateTo.getText().toString());
                intent.putExtra("employee", employee[0]);
                intent.putExtra("report", report.getReport_id());
                Setting setting = db.getSetting("pin");
                String pin= "";
                if (setting != null)
                    pin = setting.getValue();
                intent.putExtra("pin", pin);
                requestPinLauncher.launch(intent);

                //exportReport(dateFrom.getText().toString(), dateTo.getText().toString(), employee[0]);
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

    private void exportReport(String dateFrom, String dateTo, String employee, int report){
        String path = Environment.getExternalStorageDirectory().toString() + "/Download/tume.pdf";
        try
        {

            long from = new SimpleDateFormat("dd/MM/yyyy").parse(dateFrom).getTime();
            long to = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").parse(dateTo+" 23:59:59").getTime();

            if(report == 1) {
                long empid = Long.valueOf(
                        employee.substring(employee.lastIndexOf('N')+1,employee.length()));
                List<Object> data = getCommissionStatementData(from, to, empid);
                List<String[]> statement_data = (List<String[]>) data.get(0);
                double total_commission = (Double) data.get(1);
                PDFUtility.createPdf(getContext(),this,statement_data, total_commission, path,
                        true, "Commission Statement", dateFrom, dateTo, report, employee);

            }else if(report == 2){
                List<Object> data = getCommissionSummaryData(from,to);
                List<String[]> summary_data = (List<String[]>) data.get(0);
                double total_commission = (Double) data.get(1);
                PDFUtility.createPdf(getContext(),this,summary_data, total_commission, path,
                        true, "Commission Summary", dateFrom, dateTo, report,"");

            }else {
                List<String[]> income_data = getIncomeStatementData(from,to);
                PDFUtility.createPdf(getContext(),this,income_data, 0.0, path,
                        true, "Income Statement", dateFrom, dateTo, report, "");
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.e(TAG,"Error Creating Pdf");
            Toast.makeText(getContext(),"Error Creating Pdf",Toast.LENGTH_SHORT).show();
        }
    }

    private List<Object> getCommissionStatementData(long from, long to , long empid)
    {
        List<String[]> temp = new ArrayList<>();
        ArrayList<Trans_Detail> trans_details = db.getCommissionStatement(from, to, empid);
        double commission = 0.00;
        for (Trans_Detail detail: trans_details) {
            Date res = new Date(detail.getCreated());
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy HH:mm:ss");
            temp.add(new String[] { sdf.format(res), detail.getJob(), detail.getService(), String.valueOf(detail.getPrice()),
             String.valueOf(detail.getCommission())});
            commission = commission + detail.getCommission();
        }

        return Arrays.asList(temp, commission);
    }

    private List<Object> getCommissionSummaryData(long from, long to){
        List<String[]> temp = new ArrayList<>();
        ArrayList<Properties> trans_details = db.getCommissionSummary(from, to);
        double commission = 0.00;
        for(Properties properties: trans_details){
            temp.add(new String[]
                    {properties.get(1).toString() , properties.get(2).toString() ,
                            properties.get(3).toString() , properties.get(4).toString() }
            );
            commission = commission + Double.valueOf(properties.get(4).toString());
        }
        return Arrays.asList(temp, commission);
    }

    private List<String[]> getIncomeStatementData(long from, long to){
        List<String[]> temp = new ArrayList<>();
        ArrayList<Properties> statement = db.getIncomeStatement(from, to);
        for(Properties properties: statement){

            String date_created = properties.get(2).toString();
            if(date_created.trim().length()>0) {
                Date res = new Date(Long.valueOf(date_created));
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                date_created = sdf.format(res);
            }
            temp.add(new String[]
                    {properties.get(1).toString() , date_created ,
                            properties.get(3).toString() , properties.get(4).toString(),
                    properties.get(5).toString(), properties.get(6).toString(),
                    properties.get(7).toString(), properties.get(8).toString()}
            );

        }
        return temp;
    }


    private ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted ->
                    {
                        if(isGranted){
                            Toast.makeText(getContext(), "Permissions granted", Toast.LENGTH_SHORT).show();
                        }else {
                            Toast.makeText(getContext(), "Permissions denied", Toast.LENGTH_SHORT).show();
                        }

                    });

    private ActivityResultLauncher<Intent> requestPinLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            if(result.getResultCode() == 100){
                                String datefrom = result.getData().getStringExtra("datefrom");
                                String dateto = result.getData().getStringExtra("dateto");
                                String employee = result.getData().getStringExtra("employee");
                                int report = result.getData().getIntExtra("report", 0);
                                exportReport(datefrom, dateto, employee, report);
                            }
                            if(result.getResultCode() == 200){
                                Toast.makeText(getContext(), "Cancelled", Toast.LENGTH_SHORT).show();
                            }
                            if(result.getResultCode() == 300){
                                Toast.makeText(getContext(), "Wrong PIN", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });




    private boolean checkPermission(){
        boolean permission1 = ContextCompat.checkSelfPermission(getContext()
                ,Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;

        boolean permission2 = ContextCompat.checkSelfPermission(getContext()
        , Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;

        return permission1 && permission2;
    }

    private void askForPermissions(ArrayList<String> permissionsList){
        String[] newPermissionStr = new String[permissionsList.size()];
        for(int i=0; i<newPermissionStr.length; i++){
            newPermissionStr[i] = permissionsList.get(i);
        }
        if(newPermissionStr.length > 0){
            permissionsLauncher.launch(newPermissionStr);
        }else{
            showPermissionDialog();
        }
    }

    private boolean hasPermission(String permissionStr){
        return ContextCompat.checkSelfPermission(getContext(),permissionStr) == PackageManager.PERMISSION_GRANTED;
    }

    private void showPermissionDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Permission required")
                .setMessage("Some permissions need to be allowed to use this app.")
                .setPositiveButton("Ok", (dialog, which) -> { dialog.dismiss(); }
                        );
        AlertDialog alertDialog = builder.create();
        if(!alertDialog.isShowing()){
            alertDialog.show();
        }

    }


    @Override
    public void onPDFDocumentClose(File file) {
        //Toast.makeText(getContext(), "PDF generated successfully!", Toast.LENGTH_SHORT).show();
        Bundle bundle = new Bundle();
        bundle.putString("path", file.getAbsolutePath());
        Navigation.findNavController(getView()).navigate(R.id.pdf_destination, bundle);
    }



}