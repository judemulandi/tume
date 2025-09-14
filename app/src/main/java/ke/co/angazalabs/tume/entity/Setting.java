package ke.co.angazalabs.tume.entity;

public class Setting {
    private	long _id;
    private	String key;
    private	String value;

    public Setting(long _id, String key, String value) {
        this._id = _id;
        this.key = key;
        this.value = value;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
