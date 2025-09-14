package ke.co.angazalabs.tume;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.navigation.ui.AppBarConfiguration;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import ke.co.angazalabs.tume.databinding.ActivityPinBinding;
import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.util.HashUtility;

public class PinActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityPinBinding binding;
    private String dateFrom;
    private String dateTo;
    private String employee;
    private String pass;
    private long headerid;
    private boolean _void;
    private String card;
    private int report;
    private DatabaseHelper db;
    private String pin;
    private EditText enter_pin;
    private int fragment;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);
        pass = "";

        Intent intent = getIntent();
        dateFrom = intent.getStringExtra("datefrom");
        dateTo = intent.getStringExtra("dateto");
        employee = intent.getStringExtra("employee");
        headerid = intent.getIntExtra("headerid",0);
        _void = intent.getBooleanExtra("void", false);
        card = intent.getStringExtra("card");
        report = intent.getIntExtra("report", 1);
        pin = intent.getStringExtra("pin");
        ImageButton validate = findViewById(R.id.validate);
        enter_pin = (EditText) findViewById(R.id.enter_pin);
        fragment = intent.getIntExtra("fragment", 0);
        validate.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(pin != null && pin.trim().length() > 0){
                            try {
                                String salt = HashUtility.getSalt();
                                pass =  HashUtility.getSecurePin(pass, salt);
                            } catch (NoSuchAlgorithmException e) {
                                e.printStackTrace();
                            } catch (NoSuchProviderException e) {
                                e.printStackTrace();
                            }

                        }else{
                            pin = "6195";
                        }

                        if(pass.equals(pin)) {
                            Intent intent = new Intent();
                            intent.putExtra("datefrom", dateFrom);
                            intent.putExtra("dateto", dateTo);
                            intent.putExtra("employee", employee);
                            intent.putExtra("headerid",headerid);
                            intent.putExtra("void", _void);
                            intent.putExtra("card", card);
                            intent.putExtra("report", report);
                            intent.putExtra("fragment", fragment);
                            setResult(100, intent);
                        }else {
                            setResult(300);
                        }
                        finish();
                    }
                }
        );

        ImageButton cancel = findViewById(R.id.cancel);

        cancel.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        //setResult(200);
                        finish();
                    }
                }
        );


    }

    public void enterPass(View view){
        switch(view.getId()){
            case R.id.btn0:
                pass = pass + "0";
                break;
            case R.id.btn1:
                pass = pass + "1";
                break;
            case R.id.btn2:
                pass = pass + "2";
                break;
            case R.id.btn3:
                pass = pass + "3";
                break;
            case R.id.btn4:
                pass = pass + "4";
                break;
            case R.id.btn5:
                pass = pass + "5";
                break;
            case R.id.btn6:
                pass = pass + "6";
                break;
            case R.id.btn7:
                pass = pass + "7";
                break;
            case R.id.btn8:
                pass = pass + "8";
                break;
            case R.id.btn9:
                pass = pass + "9";
                break;
        }
        //EditText enter_pin = (EditText) findViewById(R.id.enter_pin);
        //String _pass="";
        //for (int i=1;i<=pass.length();i++){
            //_pass = _pass + "*";
        //}
        enter_pin.setText(pass);
        enter_pin.setSelection(enter_pin.getText().length());
    }



}