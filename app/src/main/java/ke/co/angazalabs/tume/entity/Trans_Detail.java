package ke.co.angazalabs.tume.entity;

public class Trans_Detail {
    private	long _id;
    private long subheaderid;
    private long serviceid;
    private String service;
    private double price;
    private long empid;
    private long jobid;
    private double commission;
    private long created;
    private String employee;
    private String job;

    public Trans_Detail(long _id, long subheaderid, long serviceid, String service, double price, long empid, long jobid, double commission, long created, String employee, String job) {
        this._id = _id;
        this.subheaderid = subheaderid;
        this.serviceid = serviceid;
        this.service = service;
        this.price = price;
        this.empid = empid;
        this.jobid = jobid;
        this.commission = commission;
        this.created = created;
        this.employee = employee;
        this.job = job;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public long getSubheaderid() {
        return subheaderid;
    }

    public void setSubheaderid(long subheaderid) {
        this.subheaderid = subheaderid;
    }

    public long getServiceid() {
        return serviceid;
    }

    public void setServiceid(long serviceid) {
        this.serviceid = serviceid;
    }

    public String getService() {
        return service;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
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

    public double getCommission() {
        return commission;
    }

    public void setCommission(double commission) {
        this.commission = commission;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getEmployee() {
        return employee;
    }

    public void setEmployee(String employee) {
        this.employee = employee;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }
}
