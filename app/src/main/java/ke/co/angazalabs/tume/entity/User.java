package ke.co.angazalabs.tume.entity;

public class User {
    private	long _id;
    private	String username;
    private	String password;
    private String role;
    private long created;
    private int active;

    public User(long _id, String username, String password,String role, long created, int active) {
        this._id = _id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.created = created;
        this.active = active;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
