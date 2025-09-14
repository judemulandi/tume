package ke.co.angazalabs.tume.entity;

public class Employee {
    private	long _id;
    private	String fname;
    private	String lname;
    private String mobileno;
    private long created;
    private int active;

    public Employee(long _id, String fname, String lname, String mobileno, long created, int active) {
        this._id = _id;
        this.fname = fname;
        this.lname = lname;
        this.mobileno = mobileno;
        this.created = created;
        this.active = active;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getLname() {
        return lname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }

    public String getMobileno() {
        return mobileno;
    }

    public void setMobileno(String mobileno) {
        this.mobileno = mobileno;
    }
}
