package ke.co.angazalabs.tume.service;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import ke.co.angazalabs.tume.db.DatabaseHelper;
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
import ke.co.angazalabs.tume.util.Long2Date;
import ke.co.angazalabs.tume.util.MyApplication;
import ke.co.angazalabs.tume.util.VolleySingleton;

public class DataSync{

    public static void syncUpdate(int table,  long _id, Context context){
        DatabaseHelper db = new DatabaseHelper(context);
        db.syncUpdate(1,1);
    }

    public static void syncHeader(Trans_Header header, Context context, String device){
        String URL = "https://angazalabs.co.ke/addheader.php";

            StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            try {
                                JSONObject obj = new JSONObject(response);
                                if (!obj.getBoolean("error")) {
                                    //updating the status in sqlite
                                    ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                    syncUpdate(1,header.get_id(), context);
                                    Log.e("Sync", "Sync successful: "+header.get_id());

                                }else{
                                    Log.e("Sync", "Sync failed: "+header.get_id());
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e("Sync", error.getMessage());
                        }
                    }) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    params.put("id", String.valueOf(header.get_id()));
                    params.put("deviceid", device);
                    params.put("customer", header.getCustomer() == null ? "" : header.getCustomer());
                    params.put("paid", String.valueOf(header.getPaid()));
                    params.put("balance", String.valueOf(header.getBalance()));
                    params.put("created", Long2Date.getDateFromLong(header.getCreated()));
                    params.put("voided", String.valueOf(header.getVoided()));
                    return params;
                }
            };

            VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);


    }

    public static void syncSubHeader(Trans_Sub_Header subheader, Context context, String device){
        String URL = "https://angazalabs.co.ke/addsubheader.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(2,subheader.get_id(), context);
                                Log.e("Sync", "Sync successful: "+subheader.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+obj.getString("message"));
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(subheader.get_id()));
                params.put("deviceid", device);
                params.put("headerid", String.valueOf(subheader.getHeaderid()));
                params.put("serviceid", String.valueOf(subheader.getServiceid()));
                params.put("service", subheader.getService());
                params.put("price", String.valueOf(subheader.getPrice()));
                params.put("created", Long2Date.getDateFromLong(subheader.getCreated()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);


    }

    public static void syncDetails(Trans_Detail detail, Context context, String device){
        String URL = "https://angazalabs.co.ke/adddetail.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(3,detail.get_id(), context);
                                Log.e("Sync", "Sync successful: "+detail.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+detail.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(detail.get_id()));
                params.put("deviceid", device);
                params.put("subheaderid", String.valueOf(detail.getSubheaderid()));
                params.put("serviceid", String.valueOf(detail.getServiceid()));
                params.put("service", detail.getService());
                params.put("price", String.valueOf(detail.getPrice()));
                params.put("empid", String.valueOf(detail.getEmpid()));
                params.put("jobid", String.valueOf(detail.getJobid()));
                params.put("commission", String.valueOf(detail.getCommission()));
                params.put("created", Long2Date.getDateFromLong(detail.getCreated()));
                params.put("employee", String.valueOf(detail.getEmployee()));
                params.put("job", String.valueOf(detail.getJob()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);


    }

    public static void syncTip(Trans_Tip tip, Context context, String device){
        String URL = "https://angazalabs.co.ke/addtip.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(4,tip.get_id(), context);
                                Log.e("Sync", "Sync successful: "+tip.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+tip.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(tip.get_id()));
                params.put("deviceid", device);
                params.put("headerid", String.valueOf(tip.getHeaderid()));
                params.put("tip", String.valueOf(tip.getTip()));
                params.put("empid", String.valueOf(tip.getEmpid()));
                params.put("created",  Long2Date.getDateFromLong(tip.getCreated()));
                params.put("voided", String.valueOf(tip.getVoided()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public static void syncEmployee(Employee employee, Context context, String device){
        String URL = "https://angazalabs.co.ke/addemployee.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(5,employee.get_id(), context);
                                Log.e("Sync", "Sync successful: "+employee.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+employee.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(employee.get_id()));
                params.put("deviceid", device);
                params.put("fname", employee.getFname());
                params.put("lname", employee.getLname());
                params.put("mobileno", employee.getMobileno());
                params.put("created", Long2Date.getDateFromLong(employee.getCreated()));
                params.put("active", String.valueOf(employee.getActive()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public static void syncEmpJob(Emp_Job empJob, Context context, String device){
        String URL = "https://angazalabs.co.ke/addempjob.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(6,empJob.get_id(), context);
                                Log.e("Sync", "Sync successful: "+empJob.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+empJob.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(empJob.get_id()));
                params.put("deviceid", device);
                params.put("empid", String.valueOf(empJob.getEmpid()));
                params.put("jobid", String.valueOf(empJob.getJobid()));
                params.put("active", String.valueOf(empJob.getActive()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public static void syncService(Service service, Context context, String device){
        String URL = "https://angazalabs.co.ke/addservice.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(7,service.get_id(), context);
                                Log.e("Sync", "Sync successful: "+service.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+service.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(service.get_id()));
                params.put("deviceid", device);
                params.put("service", service.getService());
                params.put("description", service.getDescription());
                params.put("price", String.valueOf(service.getPrice()));
                params.put("active",String.valueOf(service.getActive()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public static void syncServiceJob(Service_Job serviceJob, Context context, String device){
        String URL = "https://angazalabs.co.ke/addservicejob.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(8,serviceJob.get_id(), context);
                                Log.e("Sync", "Sync successful: "+serviceJob.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+serviceJob.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(serviceJob.get_id()));
                params.put("deviceid", device);
                params.put("serviceid", String.valueOf(serviceJob.getServiceid()));
                params.put("jobid", String.valueOf(serviceJob.getJobid()));
                params.put("active",String.valueOf(serviceJob.getActive()));
                params.put("commission", String.valueOf(serviceJob.getCommission()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public static void syncSetting(Setting setting, Context context, String device){
        String URL = "https://angazalabs.co.ke/addsetting.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(9,setting.get_id(), context);
                                Log.e("Sync", "Sync successful: "+setting.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+setting.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(setting.get_id()));
                params.put("deviceid", device);
                params.put("key", setting.getKey());
                params.put("value", setting.getValue());
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public static void syncJob(Job job, Context context, String device){
        String URL = "https://angazalabs.co.ke/addjob.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                Log.e("Sync", "Sync successful: "+job.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+job.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(job.get_id()));
                params.put("deviceid", device);
                params.put("job", job.getJob());
                params.put("active", String.valueOf(job.getActive()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public static void syncUser(User user, Context context, String device){
        String URL = "https://angazalabs.co.ke/adduser.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (!obj.getBoolean("error")) {
                                //updating the status in sqlite
                                ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                syncUpdate(11,user.get_id(), context);
                                Log.e("Sync", "Sync successful: "+user.get_id());

                            }else{
                                Log.e("Sync", "Sync failed: "+user.get_id());
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Sync", error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(user.get_id()));
                params.put("deviceid", device);
                params.put("username", user.getUsername());
                params.put("password", "");
                params.put("role", user.getRole());
                params.put("created", Long2Date.getDateFromLong(user.getCreated()));
                params.put("active", String.valueOf(user.getActive()));
                return params;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

}
