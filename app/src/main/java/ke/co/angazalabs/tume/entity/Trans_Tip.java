package ke.co.angazalabs.tume.entity;

public class Trans_Tip {
    private	long _id;
    private long headerid;
    private double tip;
    private long empid;
    private long created;
    private int voided;

    public Trans_Tip(long _id, long headerid, double tip, long empid, long created, int voided) {
        this._id = _id;
        this.headerid = headerid;
        this.tip = tip;
        this.empid = empid;
        this.created = created;
        this.voided = voided;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public long getHeaderid() {
        return headerid;
    }

    public void setHeaderid(long headerid) {
        this.headerid = headerid;
    }

    public double getTip() {
        return tip;
    }

    public void setTip(double tip) {
        this.tip = tip;
    }

    public long getEmpid() {
        return empid;
    }

    public void setEmpid(long empid) {
        this.empid = empid;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public int getVoided() {
        return voided;
    }

    public void setVoided(int voided) {
        this.voided = voided;
    }
}
