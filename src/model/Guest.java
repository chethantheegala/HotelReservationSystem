package model;

import java.sql.Date;import java.sql.Timestamp;
public class Guest {
    private int    guestId;
    private String fullName;
    private String email;
    private String phone;
    private String idProof;

    public Guest() {}
    public Guest(int guestId, String fullName, String email, String phone, String idProof) {
        this.guestId  = guestId;
        this.fullName = fullName;
        this.email    = email;
        this.phone    = phone;
        this.idProof  = idProof;
    }

    public int    getGuestId()  { return guestId; }
    public String getFullName() { return fullName; }
    public String getEmail()    { return email; }
    public String getPhone()    { return phone; }
    public String getIdProof()  { return idProof; }

    public void setGuestId(int guestId)    { this.guestId = guestId; }
    public void setFullName(String n)      { this.fullName = n; }
    public void setEmail(String e)         { this.email = e; }
    public void setPhone(String p)         { this.phone = p; }
    public void setIdProof(String id)      { this.idProof = id; }

    @Override public String toString() {
        return String.format("[%d] %s | %s | %s", guestId, fullName, email, phone);
    }
}
