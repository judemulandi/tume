package ke.co.angazalabs.tume;

import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.util.VolleySingleton;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LoginFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LoginFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private DatabaseHelper db;

    public LoginFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment LoginFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static LoginFragment newInstance(String param1, String param2) {
        LoginFragment fragment = new LoginFragment();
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
        View view =  inflater.inflate(R.layout.fragment_login, container, false);
        EditText email = (EditText) view.findViewById(R.id.et_email);
        EditText password = (EditText) view.findViewById(R.id.et_password);
        Button button = (Button) view.findViewById(R.id.btn_login);
        TextView message = (TextView) view.findViewById(R.id.txtMessage);
        button.setOnClickListener(new View.OnClickListener() {
                                      @Override
                                      public void onClick(View view) {
                                        if(email.getText().toString().trim().isEmpty()){
                                            message.setHighlightColor(Color.RED);
                                            message.setText("Invalid username!");
                                        }

                                        if(password.getText().toString().trim().isEmpty()){
                                            message.setHighlightColor(Color.RED);
                                            message.setText("Invalid password!");
                                        }
                                          Setting setting = db.getSetting("device");

                                          if(setting != null && !setting.getValue().trim().isEmpty()){
                                              message.setHighlightColor(Color.GREEN);
                                              message.setText("Device Linked!");
                                              return;
                                          }

                                          String URL = "https://angazalabs.co.ke/adddevice.php";

                                          StringRequest stringRequest = new StringRequest(Request.Method.POST, URL,
                                                  new Response.Listener<String>() {
                                                      @Override
                                                      public void onResponse(String response) {
                                                          try {
                                                              Log.e("Device error", response);
                                                              JSONObject obj = new JSONObject(response);
                                                              if (!obj.getBoolean("error")) {
                                                                  //updating the status in sqlite
                                                                  ///db.updateNameStatus(id, MainActivity.NAME_SYNCED_WITH_SERVER);
                                                                  Setting _setting = new Setting(0,"device",obj.getString("message"));
                                                                  db.addSettings(_setting);
                                                                  message.setHighlightColor(Color.GREEN);
                                                                  message.setText("Device Linked!");
                                                                  //getActivity().finish();


                                                              }else{
                                                                  if (obj.has("message")){
                                                                      if(obj.getString("message").equals("100")){
                                                                          message.setHighlightColor(Color.RED);
                                                                          message.setText(obj.getString("message"));
                                                                      }else if (obj.getString("message").equals("200")){
                                                                          message.setHighlightColor(Color.RED);
                                                                          message.setText("Invalid, login credentials!");
                                                                      }else{
                                                                          message.setHighlightColor(Color.RED);
                                                                          message.setText("Error linking Device, try later!");
                                                                      }
                                                                  }
                                                                  message.setHighlightColor(Color.RED);
                                                                  message.setText("Error linking Device, try later!");

                                                              }
                                                          } catch (JSONException e) {
                                                              message.setHighlightColor(Color.RED);
                                                              message.setText("Error linking Device, try later!");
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
                                                  params.put("username", email.getText().toString());
                                                  params.put("password", password.getText().toString());
                                                  return params;
                                              }
                                          };

                                          VolleySingleton.getInstance(getContext()).addToRequestQueue(stringRequest);



                                      }
                                  }
        );

        TextView link = (TextView) view.findViewById(R.id.txtLink);
        link.setLinkTextColor(Color.BLUE);
        link.setMovementMethod(LinkMovementMethod.getInstance());

        return view;
    }
}