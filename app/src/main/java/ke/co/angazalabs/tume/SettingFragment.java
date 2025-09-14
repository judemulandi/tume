package ke.co.angazalabs.tume;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.util.HashUtility;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SettingFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SettingFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private DatabaseHelper db;

    public SettingFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SettingFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static SettingFragment newInstance(String param1, String param2) {
        SettingFragment fragment = new SettingFragment();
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
        View view = inflater.inflate(R.layout.fragment_setting, container, false);
        EditText business_name = (EditText) view.findViewById(R.id.business_name);
        EditText pin = (EditText) view.findViewById(R.id.pin);
        FloatingActionButton fab = (FloatingActionButton) view.findViewById(R.id.fab_setting);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(SettingFragment.this.isVisible()) {
                    //View Services
                    //Fragment fragment = new AccountServicesFragment();
                    //FragmentManager fragmentManager = getParentFragmentManager();

                    //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
                    String _business_name = business_name.getText().toString();
                    String _pin = pin.getText().toString();
                    if(_business_name.trim().length() > 0){
                        db.addSettings(new Setting(0, "business_name", _business_name));
                    }

                    if(_pin.trim().length() > 0) {
                        try {
                            String salt = HashUtility.getSalt();
                            String securePin = HashUtility.getSecurePin(_pin, salt);
                            db.addSettings(new Setting(1,"pin",securePin));
                        } catch (NoSuchAlgorithmException e) {
                            e.printStackTrace();
                        } catch (NoSuchProviderException e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(getContext(),"Settings updated!",Toast.LENGTH_SHORT).show();
                    //Navigation.findNavController(view).navigate(R.id.action_account_service_dest);
                }
            }
        });
        return view;
    }



}