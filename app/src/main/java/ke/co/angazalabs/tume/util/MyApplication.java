package ke.co.angazalabs.tume.util;

import android.app.Application;

public class MyApplication extends Application {
   private String deviceid;

   public String getDeviceid() {
      return deviceid;
   }

   public void setDeviceid(String deviceid) {
      this.deviceid = deviceid;
   }
}
