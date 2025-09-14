package ke.co.angazalabs.tume.entity;

public class Tip {
    private	long _id;
    private	long header_id;
    private long emp_id;
    private Double tip;
    private int active;
    private long created;
    private int voided;

    public Tip(long _id, long header_id, Double tip, int active, long created, int voided) {
        this._id = _id;
        this.header_id = header_id;
        this.tip = tip;
        this.active = active;
        this.created = created;
        this.voided = voided;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public long getHeader_id() {
        return header_id;
    }

    public void setHeader_id(long header_id) {
        this.header_id = header_id;
    }

    public Double getTip() {
        return tip;
    }

    public void setTip(Double tip) {
        this.tip = tip;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public long getEmp_id() {
        return emp_id;
    }

    public void setEmp_id(long emp_id) {
        this.emp_id = emp_id;
    }

    public int getVoided() {
        return voided;
    }

    public void setVoided(int voided) {
        this.voided = voided;
    }
}
