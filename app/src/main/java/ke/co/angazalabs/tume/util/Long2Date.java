package ke.co.angazalabs.tume.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Long2Date {
    public static String getDateFromLong(long date){
        Date res = new Date(Long.valueOf(date));
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return sdf.format(res);
    }
}
