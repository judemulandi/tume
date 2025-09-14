package ke.co.angazalabs.tume.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Properties;

import ke.co.angazalabs.tume.entity.Emp_Job;
import ke.co.angazalabs.tume.entity.Employee;
import ke.co.angazalabs.tume.entity.Job;
import ke.co.angazalabs.tume.entity.Service;
import ke.co.angazalabs.tume.entity.Service_Job;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.entity.Trans_Detail;
import ke.co.angazalabs.tume.entity.Trans_Header;
import ke.co.angazalabs.tume.entity.Trans_Sub_Header;
import ke.co.angazalabs.tume.entity.Trans_Tip;
import ke.co.angazalabs.tume.entity.User;
import ke.co.angazalabs.tume.service.DataSync;
import ke.co.angazalabs.tume.util.HashUtility;
import ke.co.angazalabs.tume.util.MyApplication;

public class DatabaseHelper extends SQLiteOpenHelper {
    //Database
    static final String DB_NAME = "TUME.DB";
    static final int DB_VERSION = 52;
    String DEVICE;
    // Tables
    public static final String SERVICES_TABLE = "SERVICES";
    public static final String JOBS_TABLE = "JOBS";
    public static final String EMPLOYEES_TABLE = "EMPLOYEES";
    public static final String EMPLOYEES_JOBS_TABLE = "EMPLOYEES_JOBS";
    public static final String SERVICES_JOBS_TABLE = "SERVICES_JOBS";
    public static final String TRANSACTION_HEADER_TABLE = "TRANSACTION_HEADER";
    public static final String TRANSACTION_SUB_HEADER_TABLE = "TRANSACTION_SUB_HEADER";
    public static final String TRANSACTION_DETAILS_TABLE = "TRANSACTION_DETAIL";
    public static final String TRANSACTION_TIP_TABLE = "TRANSACTION_TIP";
    public static final String SETTINGS_TABLE = "SETTINGS";
    public static final String USERS_TABLE = "USERS";
    // Table columns
    public static final String _ID = "_id";
    public static final String SERVICE = "service";
    public static final String DESC = "description";
    public static final String PRICE = "price";
    public static final String ACTIVE = "active";
    public static final String JOB = "job";
    public static final String FIRST_NAME = "fname";
    public static final String LAST_NAME = "lname";
    public static final String MOBILE_NO =  "mobileno";
    public static final String DATE_CREATED = "created";
    public static final String EMPLOYEE_ID = "empid";
    public static final String JOB_ID = "jobid";
    public static final String SERVICE_ID = "serviceid";
    public static final String COMMISSION = "commission";
    public static final String CUSTOMER = "customer";
    public static final String PAID = "paid";
    public static final String BALANCE = "balance";
    public static final String HEADER_ID = "headerid";
    public static final String SUB_HEADER_ID = "subheaderid";
    public static final String TIP = "tip";
    public static final String VOIDED = "voided";
    public static final String EMPLOYEE = "employee";
    public static final String KEY = "_key";
    public static final String VALUE = "_value";
    public static final String SYNCED = "synced";
    public static final String USERNAME = "username";
    public static final String PASSWORD = "password";
    public static final String ROLE = "role";

    // Creating table query
    //SERVICES
    private static final String CREATE_SERVICES_TABLE = "create table " + SERVICES_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + SERVICE + " TEXT NOT NULL, " + DESC
            + " TEXT, "+ PRICE +" REAL, "+ ACTIVE +" INTEGER);";

    //JOBS
    private static final String CREATE_JOBS_TABLE = "create table " + JOBS_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + JOB + " TEXT NOT NULL, " + DESC
            + " TEXT, "+ ACTIVE +" INTEGER);";

    //EMPLOYEES
    private static final String CREATE_EMPLOYEES_TABLE = "create table " + EMPLOYEES_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + FIRST_NAME + " TEXT NOT NULL, " + LAST_NAME
            + " TEXT, "+ MOBILE_NO + " TEXT, "+ DATE_CREATED + " INTEGER," + ACTIVE +" INTEGER);";

    //EMPLOYEES_JOBS
    private static final String CREATE_EMPLOYEES_JOBS_TABLE = "create table " + EMPLOYEES_JOBS_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + EMPLOYEE_ID + " INTEGER, " + JOB_ID
            +" INTEGER, "+ACTIVE+" INTEGER);";

    //SERVICES_JOBS
    private static final String CREATE_SERVICES_JOBS_TABLE = "create table " + SERVICES_JOBS_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + SERVICE_ID + " INTEGER, " + JOB_ID
            +" INTEGER, "+ACTIVE+" INTEGER, "+ COMMISSION +" REAL DEFAULT 0.0);";

    //TRANSACTION_HEADER
    private static final String CREATE_TRANSACTION_HEADER_TABLE = "create table " + TRANSACTION_HEADER_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + CUSTOMER + " STRING, " + PAID
            +" REAL DEFAULT 0.0, "+ BALANCE + " REAL DEFAULT 0.0, " +DATE_CREATED+" INTEGER,"+ VOIDED +" INTEGER,"+ SYNCED +" INTEGER DEFAULT 0.0);";

    //TRANSACTION_SUB_HEADER
    private static final String CREATE_TRANSACTION_SUB_HEADER_TABLE = "create table " + TRANSACTION_SUB_HEADER_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + HEADER_ID + " INTEGER, " + SERVICE_ID
            +" INTEGER, "+ SERVICE + " STRING, " +PRICE+" REAL DEFAULT 0.0,"+ DATE_CREATED +" INTEGER,"+ VOIDED +" INTEGER);";

    //TRANSACTION_DETAILS
    private static final String CREATE_TRANSACTION_DETAILS_TABLE = "create table " + TRANSACTION_DETAILS_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + SUB_HEADER_ID + " INTEGER, " + SERVICE_ID
            +" INTEGER, "+ SERVICE + " STRING, " +PRICE+" REAL DEFAULT 0.0,"+ EMPLOYEE_ID +" INTEGER,"+ JOB_ID
            +" INTEGER,"+ COMMISSION + " REAL DEFAULT 0.0, " + DATE_CREATED +" INTEGER," +EMPLOYEE+ " STRING, "+ JOB +" STRING,"+VOIDED+" INTEGER);";

    //TRANSACTION_TIP
    private static final String CREATE_TRANSACTION_TIP_TABLE = "create table " + TRANSACTION_TIP_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + HEADER_ID + " INTEGER, " + TIP
            +" REAL DEFAULT 0.0, "+ EMPLOYEE_ID + " INTEGER,"  +DATE_CREATED+" INTEGER,"+ VOIDED +" INTEGER);";

    //SETTINGS
    private static final String CREATE_SETTINGS_TABLE = "create table "+ SETTINGS_TABLE + " (" + _ID
            +" INTEGER PRIMARY KEY AUTOINCREMENT, "+ KEY +  " STRING, "+ VALUE +" STRING);";

    //USERS
    private static final String CREATE_USERS_TABLE = "create table " + USERS_TABLE + "(" + _ID
            + " INTEGER PRIMARY KEY AUTOINCREMENT, " + USERNAME + " TEXT NOT NULL, " + PASSWORD
            + " TEXT, "+ ROLE + " TEXT, "+ DATE_CREATED + " INTEGER," + ACTIVE +" INTEGER);";


    private static final String alter_transaction_header = "ALTER TABLE "+ TRANSACTION_HEADER_TABLE +" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final String alter_transaction_sub_header = "ALTER TABLE "+ TRANSACTION_SUB_HEADER_TABLE +" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final String alter_transaction_tip = "ALTER TABLE "+ TRANSACTION_TIP_TABLE +" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final String alter_transaction_detail = " ALTER TABLE " + TRANSACTION_DETAILS_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final  String alter_service_job = " ALTER TABLE " + SERVICES_JOBS_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final  String alter_service = " ALTER TABLE "+ SERVICES_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final  String alter_job = " ALTER TABLE "+ JOBS_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final  String alter_employee = "  ALTER TABLE "+EMPLOYEES_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final  String alter_employee_job = " ALTER TABLE "+EMPLOYEES_JOBS_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";
    private static final String alter_setting = " ALTER TABLE "+SETTINGS_TABLE+" ADD COLUMN "+SYNCED+" INTEGER DEFAULT 0";

    private Context context;
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_SERVICES_TABLE);
        db.execSQL(CREATE_JOBS_TABLE);
        db.execSQL(CREATE_EMPLOYEES_TABLE);
        db.execSQL(CREATE_EMPLOYEES_JOBS_TABLE);
        db.execSQL(CREATE_SERVICES_JOBS_TABLE);
        db.execSQL(CREATE_TRANSACTION_HEADER_TABLE);
        db.execSQL(CREATE_TRANSACTION_SUB_HEADER_TABLE);
        db.execSQL(CREATE_TRANSACTION_DETAILS_TABLE);
        db.execSQL(CREATE_TRANSACTION_TIP_TABLE);
        db.execSQL(CREATE_SETTINGS_TABLE);
        db.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if(newVersion > oldVersion){
            //db.execSQL(CREATE_USERS_TABLE);
            //db.execSQL(alter_transaction_header);
            //db.execSQL(alter_transaction_sub_header);
            //db.execSQL(alter_transaction_detail);
            db.execSQL(alter_transaction_tip);
            db.execSQL(alter_service);
            db.execSQL(alter_service_job);
            db.execSQL(alter_employee);
            db.execSQL(alter_employee_job);
            db.execSQL(alter_job);
            db.execSQL(alter_setting);
        }
    }

    //SERVICES
    public long addService(Service service, ArrayList<Service_Job> serviceJobs){
        ContentValues values = new ContentValues();
        values.put(SERVICE, service.getService().toLowerCase(Locale.ROOT));
        values.put(DESC, service.getDescription().toLowerCase(Locale.ROOT));
        values.put(PRICE, service.getPrice());
        values.put(ACTIVE, service.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        long service_id = db.insert(SERVICES_TABLE, null, values);
        service.set_id(service_id);
        if(sync())
            DataSync.syncService(service,context, DEVICE);
        for (Service_Job job:serviceJobs) {
            job.setServiceid(service_id);
            addServiceJob(job);
        }

        return service_id;
    }

    public void updateService(Service service, ArrayList<Service_Job> jobs){
        ContentValues values = new ContentValues();
        values.put(SERVICE, service.getService());
        values.put(DESC, service.getDescription());
        values.put(PRICE, service.getPrice());
        values.put(ACTIVE, service.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        db.update(SERVICES_TABLE, values, _ID	+ "	= ?", new String[] { String.valueOf(service.get_id())});

        //Deactivate current jobs
        ArrayList<Service_Job> current_jobs = getServiceJobs(service.get_id());
        for (Service_Job job: current_jobs) {
            job.setActive(0);
            updateServiceJob(job,0);
        }

        //Save new jobs
        for (Service_Job job: jobs){
            Service_Job _job = findServiceJob(service.get_id(), job.getJobid());
            if (_job != null){
                job.set_id(_job.get_id());
                job.setActive(1);
                updateServiceJob(job,0);
            }else{
                addServiceJob(job);
            }
        }

    }

    public Service findService(String service){
        String query = "Select * FROM "	+ SERVICES_TABLE + " WHERE " + SERVICE + " = '"+service.trim()+"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Service _service = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String servicename = cursor.getString(1);
            String description = cursor.getString(2);
            Double price = cursor.getDouble(3);
            int active = cursor.getInt(4);
            _service = new Service(_id,servicename,description,price,active);
        }
        cursor.close();
        return _service;
    }

    public ArrayList<Service> getServices(){
        String query = "Select * FROM "	+ SERVICES_TABLE + " WHERE "
                + ACTIVE + " = 1 ORDER BY "+_ID+ " DESC";
        SQLiteDatabase db = this.getWritableDatabase();
        ArrayList<Service> storeServices = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String servicename = cursor.getString(1);
                String description = cursor.getString(2);
                Double price = cursor.getDouble(3);
                int active = cursor.getInt(4);
                storeServices.add(new Service(_id,servicename,description,price,active));
            }while(cursor.moveToNext());
         }
        cursor.close();
        return storeServices;


    }

    public ArrayList<Service_Job> getServiceJobs(long serviceid){
        String query = "Select * FROM "	+ SERVICES_JOBS_TABLE + " Where active = 1 And "
                +SERVICE_ID+" = "+serviceid;
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Service_Job> storeServiceJobs = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _serviceid = cursor.getLong(1);
                long _jobid = cursor.getLong(2);
                int active = cursor.getInt(3);
                double commission = cursor.getDouble(4);
                storeServiceJobs.add(new Service_Job(_id,_serviceid,_jobid,active,commission));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeServiceJobs;
    }

    public void updateServiceJob(Service_Job serviceJob, int updateCommission){
        ContentValues values = new ContentValues();
        values.put(ACTIVE, serviceJob.getActive());
        String query = "UPDATE "+SERVICES_JOBS_TABLE+" SET "+ ACTIVE + " = "+serviceJob.getActive()
                + " WHERE "+ SERVICE_ID + " = " + serviceJob.getServiceid()
                + " AND "+ JOB_ID + " = " + serviceJob.getJobid();
        if(updateCommission == 1){
            //values.put(COMMISSION, serviceJob.getCommission());
        query = "UPDATE "+SERVICES_JOBS_TABLE+" SET "+ ACTIVE + " = "+serviceJob.getActive()
                + " , " + COMMISSION + " = "+serviceJob.getCommission()
                + " WHERE "+ SERVICE_ID + " = " + serviceJob.getServiceid()
                + " AND "+ JOB_ID + " = " + serviceJob.getJobid();
        }

        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(query);
        if(sync())
            DataSync.syncServiceJob(serviceJob, context, DEVICE);
        //db.update(SERVICES_JOBS_TABLE, values, SERVICE_ID+ "	= ? AND "+JOB_ID+ " = ?" , new String[] { String.valueOf(serviceJob.getServiceid()),
        //String.valueOf(serviceJob.getJobid())});
    }

    public void addServiceJob(Service_Job serviceJob){
        ContentValues values = new ContentValues();
        values.put(SERVICE_ID, serviceJob.getServiceid());
        values.put(JOB_ID, serviceJob.getJobid());
        values.put(ACTIVE, serviceJob.getActive());
        values.put(COMMISSION, serviceJob.getCommission());
        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(SERVICES_JOBS_TABLE, null, values);
        serviceJob.set_id(_id);
        if(sync())
            DataSync.syncServiceJob(serviceJob,context, DEVICE);
    }

    public void updateServiceJobs(ArrayList<Service_Job> serviceJobs, long serviceid){
        ArrayList<Service_Job> _serviceJobs = getServiceJobs(serviceid);

        for (Service_Job job : _serviceJobs) {
            job.setActive(0);
            updateServiceJob(job,0);
        }

        for(Service_Job job: serviceJobs){
            //updateServiceJob(job);
            job.setServiceid(serviceid);
            Service_Job j = findServiceJob(serviceid,job.getJobid());
            if(j != null){
                job.set_id(j.get_id());
                updateServiceJob(job,1);
            }else {
                addServiceJob(job);
            }
        }

    }

    public Service_Job findServiceJob(long serviceid, long jobid){

        String query = "Select * FROM "	+ SERVICES_JOBS_TABLE  + " WHERE " + SERVICE_ID + " = " + serviceid
                + " AND " + JOB_ID + " = "+jobid ;
        SQLiteDatabase db = this.getReadableDatabase();
        Service_Job _serviceJob = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            long _serviceid = cursor.getLong(1);
            long _jobid = cursor.getLong(2);
            int active = cursor.getInt(3);
            double commission = cursor.getDouble(4);
            _serviceJob = new Service_Job(_id,_serviceid,_jobid,active,commission);
        }
        cursor.close();
        return _serviceJob;

    }
    //JOBS
    public void addJob(Job job){
        ContentValues values = new ContentValues();
        values.put(JOB, job.getJob().toLowerCase(Locale.ROOT));
        values.put(DESC, job.getDescription().toLowerCase(Locale.ROOT));
        values.put(ACTIVE, job.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(JOBS_TABLE, null, values);
        job.set_id(_id);
        if(sync())
            DataSync.syncJob(job,context, DEVICE);
    }

    public void updateJob(Job job){
        ContentValues values = new ContentValues();
        values.put(JOB, job.getJob());
        values.put(DESC, job.getDescription());
        values.put(ACTIVE, job.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        db.update(JOBS_TABLE, values, _ID	+ "	= ?", new String[] { String.valueOf(job.get_id())});
    }

    public Job findJob(Job job){
        String query = "Select * FROM "	+ JOBS_TABLE + " WHERE " + JOB + " = '" +job.getJob().trim() +"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Job _job = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String jobname = cursor.getString(1);
            String description = cursor.getString(2);
            int active = cursor.getInt(3);
            _job = new Job(_id,jobname,description,active);
        }
        cursor.close();
        return _job;
    }

    public ArrayList<Job> getJobs(){
        String query = "Select * FROM "	+ JOBS_TABLE
                + " WHERE " + ACTIVE + " = 1 ORDER BY " + _ID + " DESC" ;
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Job> storeJobs = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String jobname = cursor.getString(1);
                String description = cursor.getString(2);
                int active = cursor.getInt(3);
                storeJobs.add(new Job(_id,jobname,description,active));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeJobs;
    }

    public Job getJob(long jobid){
        String query = "Select * FROM "	+ JOBS_TABLE + " WHERE " + _ID + " = " + jobid;
        SQLiteDatabase db = this.getReadableDatabase();
        Job _job = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String jobname = cursor.getString(1);
            String description = cursor.getString(2);
            int active = cursor.getInt(3);
            _job = new Job(_id,jobname,description,active);
        }
        cursor.close();
        return _job;
    }

    //EMPLOYEE
    public void addEmployee(Employee employee, ArrayList<Emp_Job> jobs){
        ContentValues values = new ContentValues();
        values.put(FIRST_NAME, employee.getFname().toLowerCase(Locale.ROOT));
        values.put(LAST_NAME, employee.getLname().toLowerCase(Locale.ROOT));
        values.put(MOBILE_NO, employee.getMobileno());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(ACTIVE, employee.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        long empid = db.insert(EMPLOYEES_TABLE, null, values);
        employee.set_id(empid);
        if(sync())
            DataSync.syncEmployee(employee,context, DEVICE);
        for (Emp_Job job:jobs) {
            job.setEmpid(empid);
            addEmployeeJob(job);
        }

    }

    public void updateEmployee(Employee employee, ArrayList<Emp_Job> jobs){
        ContentValues values = new ContentValues();
        values.put(FIRST_NAME, employee.getFname().toLowerCase(Locale.ROOT));
        values.put(LAST_NAME, employee.getLname().toLowerCase(Locale.ROOT));
        values.put(MOBILE_NO, employee.getMobileno());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(ACTIVE, employee.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        db.update(EMPLOYEES_TABLE, values, _ID	+ "	= ?", new String[] { String.valueOf(employee.get_id())});

        //Deactivate current jobs
        ArrayList<Emp_Job> current_jobs = getEmpJobs(employee.get_id());
        for (Emp_Job job: current_jobs) {
            job.setActive(0);
            updateEmployeeJob(job);
        }

        //Save new jobs
        for (Emp_Job job: jobs){
            addEmployeeJob(job);
        }
    }

    public Employee findEmployee(Employee employee){
        String query = "Select * FROM "	+ EMPLOYEES_TABLE + " WHERE " + MOBILE_NO + " = '"
                + employee.getMobileno() + "'";
        SQLiteDatabase db = this.getReadableDatabase();
        Employee _employee = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String fname = cursor.getString(1);
            String lname = cursor.getString(2);
            String mobileno = cursor.getString(3);
            long created = cursor.getLong(4);
            int active = cursor.getInt(5);
            _employee = new Employee(_id,fname,lname,mobileno,created,active);
        }
        cursor.close();
        return _employee;
    }

    public ArrayList<Employee> getEmployees(ArrayList<Emp_Job> emp_jobs){
        String whereClause = "";
        for (Emp_Job job : emp_jobs) {
            whereClause = whereClause + job.getEmpid() + ",";
        }
        whereClause = whereClause.substring(0, whereClause.length() - 1);
        String query = "Select * FROM "	+ EMPLOYEES_TABLE +" WHERE "+_ID+" IN ("
                + whereClause + ")";
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Employee> storeEmps = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String fname = cursor.getString(1);
                String lname = cursor.getString(2);
                String mobileno = cursor.getString(3);
                long created = cursor.getLong(4);
                int active = cursor.getInt(5);
                storeEmps.add(new Employee(_id,fname,lname,mobileno,created,active));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeEmps;

    }

    public ArrayList<Employee> getEmployees(){
        String query = "Select * FROM "	+ EMPLOYEES_TABLE + " WHERE "+ ACTIVE
                +" = 1 ORDER BY "+ _ID +" DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Employee> storeEmps = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String fname = cursor.getString(1);
                String lname = cursor.getString(2);
                String mobileno = cursor.getString(3);
                long created = cursor.getLong(4);
                int active = cursor.getInt(5);
                storeEmps.add(new Employee(_id,fname,lname,mobileno,created,active));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeEmps;
    }

    public ArrayList<Emp_Job> getEmpJobs(long empid){
        String query = "Select * FROM "	+ EMPLOYEES_JOBS_TABLE + " Where active = 1 And "
                +EMPLOYEE_ID+" = "+empid;
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Emp_Job> storeEmpJobs = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _empid = cursor.getLong(1);
                long _jobid = cursor.getLong(2);
                int active = cursor.getInt(3);
                storeEmpJobs.add(new Emp_Job(_id,_empid,_jobid,active));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeEmpJobs;
    }

    public ArrayList<Emp_Job> getJobEmps(long jobid){
        String query = "Select * FROM "	+ EMPLOYEES_JOBS_TABLE + " Where active = 1 And "
                +JOB_ID+" = "+jobid;
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Emp_Job> storeEmpJobs = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _empid = cursor.getLong(1);
                long _jobid = cursor.getLong(2);
                int active = cursor.getInt(3);
                storeEmpJobs.add(new Emp_Job(_id,_empid,_jobid,active));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeEmpJobs;
    }

    public void updateEmployeeJob(Emp_Job empJob){
        ContentValues values = new ContentValues();
        values.put(ACTIVE, empJob.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        db.update(EMPLOYEES_JOBS_TABLE, values, _ID	+ "	= ?", new String[] { String.valueOf(empJob.get_id())});

    }

    public void addEmployeeJob(Emp_Job empJob){
        ContentValues values = new ContentValues();
        values.put(EMPLOYEE_ID, empJob.getEmpid());
        values.put(JOB_ID, empJob.getJobid());
        values.put(ACTIVE, empJob.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(EMPLOYEES_JOBS_TABLE, null, values);
        empJob.set_id(_id);
        if(sync())
            DataSync.syncEmpJob(empJob,context,DEVICE);

    }

    //TRANSACTIONS
    public ArrayList<Trans_Header> getDailyTransactionHeader(){
        String current = new SimpleDateFormat("yyyyMMdd").format(Calendar.getInstance().getTime());


        String query = "Select * FROM "+ TRANSACTION_HEADER_TABLE;
        query = query + " Where "+VOIDED+" = 0";
        try {
            query = query +" And "+DATE_CREATED+" >= "+
                    new SimpleDateFormat("yyyyMMdd").parse(current).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }

        query = query + " Order By "+ _ID + " desc";

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Trans_Header> storeTransactionHeader = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String customer = cursor.getString(1);
                double paid = cursor.getDouble(2);
                double balance = cursor.getDouble(3);
                long created = cursor.getLong(4);
                int voided = cursor.getInt(5);
                storeTransactionHeader.add(new Trans_Header(_id, customer,paid,balance,created,voided));
            }while(cursor.moveToNext());
        }
        cursor.close();
        //Collections.reverse(storeTransactionSummary);
        return storeTransactionHeader;


    }

    public void voidTransactionHeader(long headerid){
        ContentValues values = new ContentValues();
        values.put(VOIDED, 1);

        SQLiteDatabase db = this.getWritableDatabase();
        db.update( TRANSACTION_HEADER_TABLE , values, _ID	+ "	= ?", new String[] { String.valueOf(headerid)});

    }

    public void voidTransactionSubHeader(long id){
        ContentValues values = new ContentValues();
        values.put(VOIDED, 1);

        SQLiteDatabase db = this.getWritableDatabase();
        db.update( TRANSACTION_SUB_HEADER_TABLE , values, _ID	+ "	= ?", new String[] { String.valueOf(id)});

    }

    public void voidTransactionDetail(long id){

        ContentValues values = new ContentValues();
        values.put(VOIDED, 1);

        SQLiteDatabase db = this.getWritableDatabase();
        db.update( TRANSACTION_SUB_HEADER_TABLE , values, _ID	+ "	= ?", new String[] { String.valueOf(id)});


    }

    public void voidTransactionTip(long headerid){
        ContentValues values = new ContentValues();
        values.put(VOIDED, 1);

        SQLiteDatabase db = this.getWritableDatabase();
        db.update( TRANSACTION_TIP_TABLE , values, HEADER_ID	+ "	= ?", new String[] { String.valueOf(headerid)});

    }

    public Trans_Header getTransactionHeader(long id){

        String query = "Select * FROM "	+ TRANSACTION_HEADER_TABLE + " WHERE " + _ID + " = "
                + id;
        SQLiteDatabase db = this.getReadableDatabase();
        Trans_Header header = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String customer = cursor.getString(1);
            double paid = cursor.getDouble(2);
            double balance = cursor.getDouble(3);
            long created = cursor.getLong(4);
            int voided = cursor.getInt(5);
            header = new Trans_Header(_id,customer,paid,balance,created,voided);
        }
        cursor.close();
        return header;


    }

    public ArrayList<Trans_Sub_Header> getTransactionSummary(long headerid){
        String query = "Select * FROM "	+ TRANSACTION_SUB_HEADER_TABLE;
        query = query + " WHERE "+VOIDED+" = 0";
        if(headerid > 0)
            query = query + " AND " + HEADER_ID + " = "+headerid;

        query = query + " ORDER BY "+_ID+" DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Trans_Sub_Header> storeTransactionSummary = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _headerid = cursor.getLong(1);
                long serviceid = cursor.getLong(2);
                String servicename = cursor.getString(3);
                double price = cursor.getDouble(4);
                long created = cursor.getLong(5);
                int voided = cursor.getInt(6);
                storeTransactionSummary.add(new Trans_Sub_Header(_id,_headerid,serviceid,servicename,
                        price, created, voided));
            }while(cursor.moveToNext());
        }
        cursor.close();
        //Collections.reverse(storeTransactionSummary);
        return storeTransactionSummary;
    }

    public double getTotalTransactionSubHeader(){
        String query = "Select SUM("+PRICE+") FROM "+ TRANSACTION_SUB_HEADER_TABLE;
        String current = new SimpleDateFormat("yyyyMMdd").format(Calendar.getInstance().getTime());
        Calendar c = Calendar.getInstance();   // this takes current date
        c.set(Calendar.DAY_OF_MONTH, 1);

        query = query + " Where "+VOIDED+" = 0";

        try {
            query = query + " And "+DATE_CREATED+" >= "+ new SimpleDateFormat("yyyyMMdd").parse(current).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        ;

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Double> storeCommission = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        cursor.moveToFirst();
        while(cursor.isAfterLast() == false){
            storeCommission.add(cursor.getDouble(0));
            cursor.moveToNext();
        }
        cursor.close();

        return storeCommission.get(0);

    }



    public long addTransactionHeader(Trans_Header trans_header){
        ContentValues values = new ContentValues();
        values.put(CUSTOMER, trans_header.getCustomer());
        values.put(PAID, trans_header.getPaid());
        values.put(BALANCE, trans_header.getBalance());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(VOIDED, trans_header.getVoided());

        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(TRANSACTION_HEADER_TABLE, null, values);

        trans_header.set_id(_id);
        if(sync())
            DataSync.syncHeader(trans_header, context,DEVICE);

        return _id;
    }

    public long addTransactionSubHeader(Trans_Sub_Header trans_sub_header){
        ContentValues values = new ContentValues();
        values.put(HEADER_ID, trans_sub_header.getHeaderid());
        values.put(SERVICE_ID, trans_sub_header.getServiceid());
        values.put(SERVICE, trans_sub_header.getService());
        values.put(PRICE, trans_sub_header.getPrice());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(VOIDED,0);
        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(TRANSACTION_SUB_HEADER_TABLE, null, values);

        trans_sub_header.set_id(_id);
        if(sync())
            DataSync.syncSubHeader(trans_sub_header, context, DEVICE);

        return _id;
    }

    public void addTransactionDetail(Trans_Detail trans_detail){
        ContentValues values = new ContentValues();
        values.put(SUB_HEADER_ID, trans_detail.getSubheaderid());
        values.put(SERVICE_ID, trans_detail.getServiceid());
        values.put(SERVICE, trans_detail.getService());
        values.put(PRICE, trans_detail.getPrice());
        values.put(EMPLOYEE_ID, trans_detail.getEmpid());
        values.put(JOB_ID, trans_detail.getJobid());
        values.put(COMMISSION, trans_detail.getCommission());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(EMPLOYEE, trans_detail.getEmployee());
        values.put(JOB, trans_detail.getJob());
        values.put(VOIDED,0);
        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(TRANSACTION_DETAILS_TABLE, null, values);

        trans_detail.set_id(_id);
        if(sync())
            DataSync.syncDetails(trans_detail, context, DEVICE);
    }

    public double getTotalCommission(long subheaderid){
        String query = "Select SUM("+ COMMISSION +") AS commission FROM "	+ TRANSACTION_DETAILS_TABLE;
        if(subheaderid > 0)
            query = query + " WHERE " + SUB_HEADER_ID + " = "+subheaderid;

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Double> storeCommission = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        cursor.moveToFirst();
        while(cursor.isAfterLast() == false){
            storeCommission.add(cursor.getDouble(0));
            cursor.moveToNext();
        }
        cursor.close();

        return storeCommission.get(0);

    }

    public ArrayList<Trans_Detail> getCommissionStatement(long datefrom, long dateto, long empid){
        String query = "Select * FROM "	+ TRANSACTION_DETAILS_TABLE;
        query = query + " WHERE " + DATE_CREATED + " >= "+datefrom;
        query = query + " AND " + DATE_CREATED + " <= "+dateto;
        query = query + " AND " + EMPLOYEE_ID + " = "+empid;
        query = query + " AND " + VOIDED + " = 0";
        query = query + " ORDER BY "+_ID+" ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Trans_Detail> storeTransactionDetail = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _subheaderid = cursor.getLong(1);
                long serviceid = cursor.getLong(2);
                String servicename = cursor.getString(3);
                double price = cursor.getDouble(4);
                long _empid = cursor.getLong(5);
                long jobid = cursor.getLong(6);
                double commission = cursor.getDouble(7);
                long created = cursor.getLong(8);
                String employee = cursor.getString(9);
                String job = cursor.getString(10);
                storeTransactionDetail.add(
                        new Trans_Detail(_id,
                                _subheaderid,
                                serviceid,
                                servicename,
                                price,
                                _empid,
                                jobid,
                                commission,
                                created,
                                employee,
                                job));

            }while(cursor.moveToNext());
        }
        cursor.close();
        //Collections.reverse(storeTransactionDetail);
        return storeTransactionDetail;
    }

    public ArrayList<Properties> getCommissionSummary(long datefrom, long dateto){
        String query = "Select service, employee, job, sum(commission) FROM "	+ TRANSACTION_DETAILS_TABLE;
        query = query + " WHERE " + DATE_CREATED + " >= "+datefrom;
        query = query + " AND " + DATE_CREATED + " <= "+dateto;
        query = query + " AND " + VOIDED + " = 0";
        query = query + " GROUP BY employee,job ";
        query = query + " ORDER BY service asc";

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Properties> storeTransactionDetail = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                String service = cursor.getString(0);
                String employee = cursor.getString(1);
                String job = cursor.getString(2);
                double commission = cursor.getDouble(3);

                Properties properties = new Properties();
                properties.put(1, service);
                properties.put(2, employee);
                properties.put(3, job);
                properties.put(4, commission);

                storeTransactionDetail.add(
                        properties
                        );

            }while(cursor.moveToNext());
        }
        cursor.close();
        //Collections.reverse(storeTransactionDetail);
        return storeTransactionDetail;
    }

    public ArrayList<String> getDistinctServices(long datefrom, long dateto) {
        String query = "Select DISTINT "+SERVICE+" FROM "	+ TRANSACTION_SUB_HEADER_TABLE;
        query = query + " WHERE " + DATE_CREATED + " >= "+datefrom;
        query = query + " AND " + DATE_CREATED + " <= "+dateto;
        query = query + " AND " + VOIDED + " = 0";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        ArrayList<String> storeServices = new ArrayList<>();
        if	(cursor.moveToFirst()){
            do {
                String service = cursor.getString(0);
                storeServices.add(
                        service
                );

            }while(cursor.moveToNext());
        }
        cursor.close();
        return  storeServices;
    }

    public ArrayList<Integer> getTransactionHeaders(long datefrom, long dateto) {
        String query = "Select "+_ID+" FROM "	+ TRANSACTION_HEADER_TABLE;
        query = query + " WHERE " + DATE_CREATED + " BETWEEN "+datefrom;
        query = query + " AND " +dateto;
        query = query + " AND " + VOIDED + " = 0";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        ArrayList<Integer> store = new ArrayList<>();
        if	(cursor.moveToFirst()){
            do {
                store.add(
                        cursor.getInt(0)
                );

            }while(cursor.moveToNext());
        }
        cursor.close();
        return  store;
    }


    public ArrayList<Properties> getIncomeStatement(long datefrom, long dateto) {
        //ArrayList<String> services = getDistinctServices(datefrom,dateto);
        ArrayList<Integer> headers =  getTransactionHeaders(datefrom, dateto);
        double total_paid = 0.0;
        double total_service_price = 0.0;
        double total_balance = 0.0;
        double total_commission = 0.0;
        double total_tips = 0.0;
        double total_net_profit = 0.0;
        Properties properties = new Properties();
        ArrayList<Properties> propertiesArrayList = new ArrayList<>();
        for (Integer headerid: headers) {
            Trans_Header header = getTransactionHeader(headerid);
            double paid = getTransactionHeader_TotalPaid(headerid);
            double service_price = getTransactionSubHeader_TotalPrice(headerid);
            double tips = getTotalTips(headerid);
            double balance = paid - (service_price + tips);
            double commission = getTotalCommission(headerid);
            double net_profit = paid - (balance + commission + tips);
            properties = new Properties();
            properties.put(1, headerid);
            properties.put(2, header.getCreated());
            properties.put(3, paid);
            properties.put(4, service_price);
            properties.put(5, balance);
            properties.put(6, commission);
            properties.put(7, tips);
            properties.put(8, net_profit);

            total_paid = paid + total_paid;
            total_service_price = service_price + total_service_price;
            total_balance = balance + total_balance;
            total_commission = commission + total_commission;
            total_tips = tips + total_tips;
            total_net_profit = net_profit + total_net_profit;

            propertiesArrayList.add(properties);
        }
        properties = new Properties();
        properties.put(1, "TOTAL");
        properties.put(2, "");
        properties.put(3, total_paid);
        properties.put(4, total_service_price);
        properties.put(5, total_balance);
        properties.put(6, total_commission);
        properties.put(7, total_tips);
        properties.put(8, total_net_profit);

        propertiesArrayList.add(properties);
        return propertiesArrayList;
    }

    public double getTotalCommission(int headerid){
        String query = " Select SUM("+COMMISSION+") FROM "+TRANSACTION_DETAILS_TABLE;
        query = query + " Where "+SUB_HEADER_ID+" IN (";
        query = query + "Select "+_ID+" FROM "+ TRANSACTION_SUB_HEADER_TABLE;
        query = query + " Where "+HEADER_ID+" = "+headerid+")";


        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Double> store = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        cursor.moveToFirst();
        while(cursor.isAfterLast() == false){
            store.add(cursor.getDouble(0));
            cursor.moveToNext();
        }
        cursor.close();

        return store.get(0);

    }


    public double getTotalTips(int headerid){
        String query = "Select SUM("+TIP+") FROM "+ TRANSACTION_TIP_TABLE;
        query = query + " Where "+HEADER_ID+" = "+headerid;

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Double> store = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        cursor.moveToFirst();
        while(cursor.isAfterLast() == false){
            store.add(cursor.getDouble(0));
            cursor.moveToNext();
        }
        cursor.close();

        return store.get(0);

    }


    public double getTransactionSubHeader_TotalPrice(int headerid){
        String query = "Select SUM("+PRICE+") FROM "+ TRANSACTION_SUB_HEADER_TABLE;
        query = query + " Where "+HEADER_ID+" = "+headerid;

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Double> store = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        cursor.moveToFirst();
        while(cursor.isAfterLast() == false){
            store.add(cursor.getDouble(0));
            cursor.moveToNext();
        }
        cursor.close();

        return store.get(0);

    }

    public double getTransactionHeader_TotalPaid(int headerid){
        String query = "Select SUM("+PAID+") FROM "+ TRANSACTION_HEADER_TABLE;
        query = query + " Where "+_ID+" = "+headerid;


        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Double> store = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        cursor.moveToFirst();
        while(cursor.isAfterLast() == false){
            store.add(cursor.getDouble(0));
            cursor.moveToNext();
        }
        cursor.close();

        return store.get(0);

    }



    public ArrayList<Trans_Detail> getTransactionDetail(long subheaderid){
        String query = "Select * FROM "	+ TRANSACTION_DETAILS_TABLE;
        if(subheaderid > 0)
            query = query + " WHERE " + SUB_HEADER_ID + " = "+subheaderid;

        query = query + " ORDER BY "+_ID+" DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Trans_Detail> storeTransactionDetail = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _subheaderid = cursor.getLong(1);
                long serviceid = cursor.getLong(2);
                String servicename = cursor.getString(3);
                double price = cursor.getDouble(4);
                long empid = cursor.getLong(5);
                long jobid = cursor.getLong(6);
                double commission = cursor.getDouble(7);
                long created = cursor.getLong(8);
                String employee = cursor.getString(9);
                String job = cursor.getString(10);
                storeTransactionDetail.add(
                        new Trans_Detail(_id,
                                _subheaderid,
                                serviceid,
                                servicename,
                                price,
                                empid,
                                jobid,
                                commission,
                                created,
                                employee,
                                job));

            }while(cursor.moveToNext());
        }
        cursor.close();
        //Collections.reverse(storeTransactionDetail);
        return storeTransactionDetail;
    }


    public long addTransactionTip(Trans_Tip trans_tip){
        ContentValues values = new ContentValues();
        values.put(HEADER_ID, trans_tip.getHeaderid());
        values.put(TIP, trans_tip.getTip());
        values.put(EMPLOYEE_ID, trans_tip.getEmpid());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(VOIDED,0);
        SQLiteDatabase db = this.getWritableDatabase();
        long _id = db.insert(TRANSACTION_TIP_TABLE, null, values);
        trans_tip.set_id(_id);
        if(sync())
            DataSync.syncTip(trans_tip,context, DEVICE);

        return _id;
    }

    public ArrayList<String[]> getTransactionTip(long headerid){
        String query = "Select TRANSACTION_TIP._id, TRANSACTION_TIP.headerid, TRANSACTION_TIP.tip," +
                " EMPLOYEES._Id, EMPLOYEES.fname  FROM "	+ TRANSACTION_TIP_TABLE;
        query = query + " Left outer join " + EMPLOYEES_TABLE;
        query = query + " on EMPLOYEES._Id = TRANSACTION_TIP.empid";
        if(headerid > 0)
            query = query + " WHERE TRANSACTION_TIP." + HEADER_ID + " = "+headerid;

        query = query + " ORDER BY TRANSACTION_TIP."+_ID+" DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String[]> storeTransactionTip = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                long _headerid = cursor.getLong(1);
                double tip = cursor.getDouble(2);
                long empid = cursor.getLong(3);
                String fname = cursor.getString(4);
                String temp[] = {String.valueOf(_id),String.valueOf(_headerid), String.valueOf(tip), String.valueOf(empid),fname};
                storeTransactionTip.add(temp);
            }while(cursor.moveToNext());
        }
        cursor.close();
        //Collections.reverse(storeTransactionSummary);
        return storeTransactionTip;
    }


    //SETTINGS
    public void addSettings(Setting setting){

        Setting _setting = getSetting(setting.getKey());
        ContentValues values = new ContentValues();
        values.put(KEY, setting.getKey());
        values.put(VALUE, setting.getValue());
        if(_setting == null){
            SQLiteDatabase db = this.getWritableDatabase();
            long _id = db.insert(SETTINGS_TABLE, null, values);
            setting.set_id(_id);
        }else{
            SQLiteDatabase db = this.getWritableDatabase();
            db.update(SETTINGS_TABLE, values, _ID	+ "	= ?", new String[] { String.valueOf(_setting.get_id())});

        }
        if(sync())
            DataSync.syncSetting(setting,context,DEVICE);
    }

    public Setting getSetting(String key){
        String query = "Select * FROM "	+ SETTINGS_TABLE + " WHERE " + KEY + " = '" + key +"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Setting setting = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String _key = cursor.getString(1);
            String value = cursor.getString(2);
            setting = new Setting(_id,_key,value);
        }
        cursor.close();
        return setting;
    }


    //Util
    public long rowCount(String table){
        String query = "Select count(*) FROM "	+ table;
        if(!table.equals("TRANSACTION_HEADER"))
            query = query + " WHERE " + ACTIVE + " = 1";
        SQLiteDatabase db = this.getReadableDatabase();
        SQLiteStatement stmt = db.compileStatement(query);
        return stmt.simpleQueryForLong();
    }

    public void syncUpdate(int table, long _id){
        String TABLE = "";
        switch (table){
            case 1:
                TABLE = TRANSACTION_HEADER_TABLE;
                break;
            case 2:
                TABLE = TRANSACTION_SUB_HEADER_TABLE;
                break;
            case 3:
                TABLE = TRANSACTION_DETAILS_TABLE;
            case 4:
                TABLE = TRANSACTION_TIP_TABLE;
            case 5:
                TABLE = EMPLOYEES_TABLE;
            case 6:
                TABLE = EMPLOYEES_JOBS_TABLE;
            case 7:
                TABLE = SERVICES_TABLE;
            case 8:
                TABLE = SERVICES_JOBS_TABLE;
                break;
            case 9:
                TABLE = SETTINGS_TABLE;
                break;
            case 10:
                TABLE = JOBS_TABLE;
                break;
            case 11:
                TABLE = USERS_TABLE;
                break;
        }

        String updsql = "UPDATE "+TABLE+" SET  "+SYNCED+" = 1"
                + " WHERE "+_ID+" = "+_id;
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(updsql);

    }


    public boolean sync(){
        DEVICE = ((MyApplication) context.getApplicationContext()).getDeviceid();
        return DEVICE != null && DEVICE.isEmpty() == false;
    }


    public void syncTransactionHeader(){

        String query = "Select * FROM "+ TRANSACTION_HEADER_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String customer = cursor.getString(1);
                double paid = cursor.getDouble(2);
                double balance = cursor.getDouble(3);
                long created = cursor.getLong(4);
                int voided = cursor.getInt(5);
                if(sync())
                    DataSync.syncHeader(new Trans_Header(_id, customer,paid,balance,created,voided),context, DEVICE);
            }while(cursor.moveToNext());
        }
        cursor.close();
    }

    public void syncTransactionSubHeader(){

        String query = "Select * FROM "+ TRANSACTION_SUB_HEADER_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = Integer.parseInt(cursor.getString(0));
                long headerid = Integer.parseInt(cursor.getString(1));
                long serviceid = Integer.parseInt(cursor.getString(2));
                String service = cursor.getString(3);
                double price = cursor.getDouble(4);
                long created = cursor.getInt(5);
                int voided = cursor.getInt(6);
                if(sync())
                    DataSync.syncSubHeader(new Trans_Sub_Header(_id, headerid, serviceid, service, price, created, voided),context, DEVICE);
            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncTransactionDetail(){

        String query = "Select * FROM "+ TRANSACTION_DETAILS_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {

                int _id = Integer.parseInt(cursor.getString(0));
                long _subheaderid = cursor.getLong(1);
                long serviceid = cursor.getLong(2);
                String servicename = cursor.getString(3);
                double price = cursor.getDouble(4);
                long empid = cursor.getLong(5);
                long jobid = cursor.getLong(6);
                double commission = cursor.getDouble(7);
                long created = cursor.getLong(8);
                String employee = cursor.getString(9);
                String job = cursor.getString(10);
                if(sync())
                   DataSync.syncDetails(
                        new Trans_Detail(_id,
                                _subheaderid,
                                serviceid,
                                servicename,
                                price,
                                empid,
                                jobid,
                                commission,
                                created,
                                employee,
                                job), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncTransactionTip(){

        String query = "Select * FROM "+ TRANSACTION_TIP_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {

                long _id = cursor.getLong(0);
                long headerid = cursor.getLong(1);
                double tip = cursor.getDouble(2);
                long empid = cursor.getLong(3);
                long created = cursor.getLong(4);
                int voided = cursor.getInt(5);
                if(sync())
                    DataSync.syncTip(
                            new Trans_Tip(_id,
                                    headerid,
                                    tip,
                                    empid,
                                    created,
                                    voided), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncEmployee(){

        String query = "Select * FROM "+ EMPLOYEES_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = cursor.getLong(0);
                String fname = cursor.getString(1);
                String lname = cursor.getString(2);
                String mobileno = cursor.getString(3);
                long created = cursor.getLong(4);
                int active = cursor.getInt(5);
                if(sync())
                    DataSync.syncEmployee(
                            new Employee(_id,
                                    fname,
                                    lname,
                                    mobileno,
                                    created,
                                    active), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncEmployeeJob(){

        String query = "Select * FROM "+ EMPLOYEES_JOBS_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = cursor.getLong(0);
                long empid = cursor.getLong(1);
                long jobid = cursor.getLong(2);
                int active = cursor.getInt(3);
                if(sync())
                    DataSync.syncEmpJob(
                            new Emp_Job(_id,
                                    empid,
                                    jobid,
                                    active), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncService(){

        String query = "Select * FROM "+ SERVICES_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = cursor.getLong(0);
                String service = cursor.getString(1);
                String description = cursor.getString(2);
                double price = cursor.getDouble(3);
                int active = cursor.getInt(4);
                if(sync())
                    DataSync.syncService(
                            new Service(_id,
                                    service,
                                    description,
                                    price,
                                    active), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncServiceJob(){

        String query = "Select * FROM "+ SERVICES_JOBS_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = cursor.getLong(0);
                long serviceid = cursor.getLong(1);
                long jobid = cursor.getLong(2);
                int active = cursor.getInt(3);
                double commission = cursor.getDouble(4);
                if(sync())
                    DataSync.syncServiceJob(
                            new Service_Job(_id,
                                    serviceid,
                                    jobid,
                                    active,
                                    commission), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncSetting(){

        String query = "Select * FROM "+ SETTINGS_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = cursor.getLong(0);
                String key = cursor.getString(1);
                String value = cursor.getString(2);
                if(sync())
                    DataSync.syncSetting(
                            new Setting(_id,
                                    key,
                                    value), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public void syncJob(){

        String query = "Select * FROM "+ JOBS_TABLE;
        query = query + " WHERE "+SYNCED+" = 0";



        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                long _id = cursor.getLong(0);
                String job = cursor.getString(1);
                String description = cursor.getString(2);
                int active = cursor.getInt(3);
                if(sync())
                    DataSync.syncJob(
                            new Job(_id,
                                    job,
                                    description,
                                    active), context, DEVICE);

            }while(cursor.moveToNext());
        }
        cursor.close();

    }

    public ArrayList<User> getUsers(){
        String query = "Select * FROM "	+ USERS_TABLE + " WHERE "
                + ACTIVE + " = 1 ORDER BY "+_ID+ " DESC";
        SQLiteDatabase db = this.getWritableDatabase();
        ArrayList<User> storeUsers = new ArrayList<>();
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            do {
                int _id = Integer.parseInt(cursor.getString(0));
                String username = cursor.getString(1);
                String password = cursor.getString(2);
                String role = cursor.getString(3);
                long created = cursor.getLong(4);
                int active = cursor.getInt(5);
                storeUsers.add(new User(_id,username,password,role,created,active));
            }while(cursor.moveToNext());
        }
        cursor.close();
        return storeUsers;

    }

    public User findUser(String username){
        String query = "Select * FROM "	+ USERS_TABLE + " WHERE " + USERNAME + " = '"+username.trim()+"'";
        SQLiteDatabase db = this.getReadableDatabase();
        User _user = null;
        Cursor cursor = db.rawQuery(query,	null);
        if	(cursor.moveToFirst()){
            int _id = Integer.parseInt(cursor.getString(0));
            String _username = cursor.getString(1);
            String password = cursor.getString(2);
            String role = cursor.getString(3);
            long created = cursor.getLong(4);
            int active = cursor.getInt(5);
            _user = new User(_id,_username,password,role, created,active);
        }
        cursor.close();
        return _user;
    }

    public void addUser(User user){
        ContentValues values = new ContentValues();
        values.put(USERNAME, user.getUsername().toLowerCase(Locale.ROOT));
        values.put(PASSWORD, HashUtility.getSecurePin(user.getPassword().trim(), "$?4f&"));
        values.put(ROLE, user.getRole());
        values.put(DATE_CREATED, System.currentTimeMillis());
        values.put(ACTIVE, user.getActive());

        SQLiteDatabase db = this.getWritableDatabase();
        long userid = db.insert(EMPLOYEES_TABLE, null, values);
        user.set_id(userid);
        if(sync())
            DataSync.syncUser(user,context, DEVICE);


    }


}
