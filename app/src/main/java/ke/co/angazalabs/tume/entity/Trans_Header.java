package ke.co.angazalabs.tume.entity;

public class Trans_Header {
    private	long _id;
    private String customer;
    private double paid;
    private double balance;
    private long created;
    private int voided;

    public Trans_Header(long _id, String customer, double paid, double balance, long created, int voided) {
        this._id = _id;
        this.customer = customer;
        this.paid = paid;
        this.balance = balance;
        this.created = created;
        this.voided = voided;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public double getPaid() {
        return paid;
    }

    public void setPaid(double paid) {
        this.paid = paid;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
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
