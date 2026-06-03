package model;

import java.sql.Date;import java.sql.Timestamp;
public class Staff {
    private int    staffId;
    private String fullName;
    private String role;
    private String email;

    public Staff() {}
    public Staff(int staffId, String fullName, String role, String email) {
        this.staffId  = staffId;
        this.fullName = fullName;
        this.role     = role;
        this.email    = email;
    }

    public int    getStaffId()  { return staffId; }
    public String getFullName() { return fullName; }
    public String getRole()     { return role; }
    public String getEmail()    { return email; }

    @Override public String toString() {
        return String.format("[%d] %s (%s)", staffId, fullName, role);
    }
}
