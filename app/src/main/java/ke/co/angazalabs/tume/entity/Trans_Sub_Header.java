package ke.co.angazalabs.tume.entity;

public class Trans_Sub_Header {

    private	long _id;
    private long headerid;
    private long serviceid;
    private String service;
    private double price;
    private long created;
    private int voided;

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

    public long getServiceid() {
        return serviceid;
    }

    public void setServiceid(long serviceid) {
        this.serviceid = serviceid;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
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

    public Trans_Sub_Header(long _id, long headerid, long serviceid, String service, double price, long created, int voided) {
        this._id = _id;
        this.headerid = headerid;
        this.serviceid = serviceid;
        this.service = service;
        this.price = price;
        this.created = created;
        this.voided = voided;
    }
}
