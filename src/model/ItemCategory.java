package model;

import java.sql.Timestamp;

public class ItemCategory {
    private int itemCategoryId;
    private String itemCategoryName;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public int getItemCategoryId() { return itemCategoryId; }
    public void setItemCategoryId(int itemCategoryId) { this.itemCategoryId = itemCategoryId; }

    public String getItemCategoryName() { return itemCategoryName; }
    public void setItemCategoryName(String itemCategoryName) { this.itemCategoryName = itemCategoryName; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
