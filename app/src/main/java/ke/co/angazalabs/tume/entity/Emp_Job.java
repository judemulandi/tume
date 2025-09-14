package ke.co.angazalabs.tume.entity;

public class Emp_Job {
    private	long _id;
    private long empid;
    private long jobid;
    private int active;

    public Emp_Job(long _id, long empid, long jobid, int active) {
        this._id = _id;
        this.empid = empid;
        this.jobid = jobid;
        this.active = active;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public long getEmpid() {
        return empid;
    }

    public void setEmpid(long empid) {
        this.empid = empid;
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
}
