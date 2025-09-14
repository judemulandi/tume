package ke.co.angazalabs.tume.entity;

import android.os.Parcel;
import android.os.Parcelable;

public class Transaction implements Parcelable {
    private int transaction_type;
    private	long service_id;
    private	String service_name;
    private	String service_description;
    private Double service_price;
    private int service_active;
    private boolean service_isChecked = false;

    private	long tip_id;
    private	long tip_header_id;
    private long tip_emp_id;
    private Double tip_amount;
    private int tip_active;
    private long tip_created;

    public Transaction(int transaction_type, long service_id, String service_name, String service_description, Double service_price, int service_active, boolean service_isChecked, long tip_id, long tip_header_id, long tip_emp_id, Double tip_amount, int tip_active, long tip_created) {
        this.transaction_type = transaction_type;
        this.service_id = service_id;
        this.service_name = service_name;
        this.service_description = service_description;
        this.service_price = service_price;
        this.service_active = service_active;
        this.service_isChecked = service_isChecked;
        this.tip_id = tip_id;
        this.tip_header_id = tip_header_id;
        this.tip_emp_id = tip_emp_id;
        this.tip_amount = tip_amount;
        this.tip_active = tip_active;
        this.tip_created = tip_created;
    }

    protected Transaction(Parcel in) {
        transaction_type = in.readInt();
        service_id = in.readLong();
        service_name = in.readString();
        service_description = in.readString();
        if (in.readByte() == 0) {
            service_price = null;
        } else {
            service_price = in.readDouble();
        }
        service_active = in.readInt();
        service_isChecked = in.readByte() != 0;
        tip_id = in.readLong();
        tip_header_id = in.readLong();
        tip_emp_id = in.readLong();
        if (in.readByte() == 0) {
            tip_amount = null;
        } else {
            tip_amount = in.readDouble();
        }
        tip_active = in.readInt();
        tip_created = in.readLong();
    }

    public static final Creator<Transaction> CREATOR = new Creator<Transaction>() {
        @Override
        public Transaction createFromParcel(Parcel in) {
            return new Transaction(in);
        }

        @Override
        public Transaction[] newArray(int size) {
            return new Transaction[size];
        }
    };

    public int getTransaction_type() {
        return transaction_type;
    }

    public void setTransaction_type(int transaction_type) {
        this.transaction_type = transaction_type;
    }

    public long getService_id() {
        return service_id;
    }

    public void setService_id(long service_id) {
        this.service_id = service_id;
    }

    public String getService_name() {
        return service_name;
    }

    public void setService_name(String service_name) {
        this.service_name = service_name;
    }

    public String getService_description() {
        return service_description;
    }

    public void setService_description(String service_description) {
        this.service_description = service_description;
    }

    public Double getService_price() {
        return service_price;
    }

    public void setService_price(Double service_price) {
        this.service_price = service_price;
    }

    public int getService_active() {
        return service_active;
    }

    public void setService_active(int service_active) {
        this.service_active = service_active;
    }

    public boolean isService_isChecked() {
        return service_isChecked;
    }

    public void setService_isChecked(boolean service_isChecked) {
        this.service_isChecked = service_isChecked;
    }

    public long getTip_id() {
        return tip_id;
    }

    public void setTip_id(long tip_id) {
        this.tip_id = tip_id;
    }

    public long getTip_header_id() {
        return tip_header_id;
    }

    public void setTip_header_id(long tip_header_id) {
        this.tip_header_id = tip_header_id;
    }

    public long getTip_emp_id() {
        return tip_emp_id;
    }

    public void setTip_emp_id(long tip_emp_id) {
        this.tip_emp_id = tip_emp_id;
    }

    public Double getTip_amount() {
        return tip_amount;
    }

    public void setTip_amount(Double tip_amount) {
        this.tip_amount = tip_amount;
    }

    public int getTip_active() {
        return tip_active;
    }

    public void setTip_active(int tip_active) {
        this.tip_active = tip_active;
    }

    public long getTip_created() {
        return tip_created;
    }

    public void setTip_created(long tip_created) {
        this.tip_created = tip_created;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(transaction_type);
        parcel.writeLong(service_id);
        parcel.writeString(service_name);
        parcel.writeString(service_description);
        if (service_price == null) {
            parcel.writeByte((byte) 0);
        } else {
            parcel.writeByte((byte) 1);
            parcel.writeDouble(service_price);
        }
        parcel.writeInt(service_active);
        parcel.writeByte((byte) (service_isChecked ? 1 : 0));
        parcel.writeLong(tip_id);
        parcel.writeLong(tip_header_id);
        parcel.writeLong(tip_emp_id);
        if (tip_amount == null) {
            parcel.writeByte((byte) 0);
        } else {
            parcel.writeByte((byte) 1);
            parcel.writeDouble(tip_amount);
        }
        parcel.writeInt(tip_active);
        parcel.writeLong(tip_created);
    }

    public Transaction(){

    }

}
