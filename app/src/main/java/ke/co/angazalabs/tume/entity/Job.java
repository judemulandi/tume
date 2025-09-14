package ke.co.angazalabs.tume.entity;

public class Job {
    private	long _id;
    private	String job;
    private	String description;
    private int active;

    public Job(long _id, String job, String description, int active) {
        this._id = _id;
        this.job = job;
        this.description = description;
        this.active = active;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }
}
