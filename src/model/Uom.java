package model;

import java.sql.Timestamp;

public class Uom {
    private int uomId;
    private String uomName;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public int getUomId() { return uomId; }
    public void setUomId(int uomId) { this.uomId = uomId; }

    public String getUomName() { return uomName; }
    public void setUomName(String uomName) { this.uomName = uomName; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
