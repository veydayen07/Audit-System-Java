package model;

import java.sql.Timestamp;

public class ItemClass {
    private int itemClassId;
    private String itemClassName;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public int getItemClassId() { return itemClassId; }
    public void setItemClassId(int itemClassId) { this.itemClassId = itemClassId; }

    public String getItemClassName() { return itemClassName; }
    public void setItemClassName(String itemClassName) { this.itemClassName = itemClassName; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
