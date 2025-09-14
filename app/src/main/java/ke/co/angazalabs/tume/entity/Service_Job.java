package ke.co.angazalabs.tume.entity;

public class Service_Job {
    private	long _id;
    private long serviceid;
    private long jobid;
    private int active;
    private double commission;

    public Service_Job(long _id, long serviceid, long jobid, int active, double commission) {
        this._id = _id;
        this.serviceid = serviceid;
        this.jobid = jobid;
        this.active = active;
        this.commission = commission;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public long getJobid() {
        return jobid;
    }

    public void setJobid(long jobid) {
        this.jobid = jobid;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }

    public long getServiceid() {
        return serviceid;
    }

    public void setServiceid(long serviceid) {
        this.serviceid = serviceid;
    }

    public double getCommission() {
        return commission;
    }

    public void setCommission(double commission) {
        this.commission = commission;
    }
}
