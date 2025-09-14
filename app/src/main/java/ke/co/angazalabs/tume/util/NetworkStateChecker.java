package ke.co.angazalabs.tume.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import ke.co.angazalabs.tume.db.DatabaseHelper;

public class NetworkStateChecker extends BroadcastReceiver {

    private Context context;
    private DatabaseHelper db;
    @Override
    public void onReceive(Context context, Intent intent) {
        this.context = context;

        db = new DatabaseHelper(context);

        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

        if(activeNetwork != null){
            if(activeNetwork.getType() == ConnectivityManager.TYPE_WIFI || activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE){
                db.syncTransactionHeader();

                db.syncTransactionSubHeader();

                db.syncTransactionDetail();

                db.syncTransactionTip();

                db.syncEmployee();

                db.syncEmployeeJob();

                db.syncJob();

                db.syncService();

                db.syncServiceJob();

                db.syncSetting();

            }
        }
    }
}
