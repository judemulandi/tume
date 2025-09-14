package ke.co.angazalabs.tume.entity;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Service implements Serializable, Parcelable {
    private	long _id;
    private	String service;
    private	String description;
    private Double price;
    private int active;
    private boolean isChecked = false;

    public Service(long _id, String service, String description, Double price, int active) {
        this._id = _id;
        this.service = service;
        this.description = description;
        this.price = price;
        this.active = active;
    }

    protected Service(Parcel in) {
        _id = in.readLong();
        service = in.readString();
        description = in.readString();
        if (in.readByte() == 0) {
            price = null;
        } else {
            price = in.readDouble();
        }
        active = in.readInt();
        isChecked = in.readByte() != 0;
    }

    public static final Creator<Service> CREATOR = new Creator<Service>() {
        @Override
        public Service createFromParcel(Parcel in) {
            return new Service(in);
        }

        @Override
        public Service[] newArray(int size) {
            return new Service[size];
        }
    };

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setAmount(Double price) {
        this.price = price;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(_id);
        parcel.writeString(service);
        parcel.writeString(description);
        if (price == null) {
            parcel.writeByte((byte) 0);
        } else {
            parcel.writeByte((byte) 1);
            parcel.writeDouble(price);
        }
        parcel.writeInt(active);
        parcel.writeByte((byte) (isChecked ? 1 : 0));
    }
}
