package model;

import java.math.BigDecimal;

public class MasterItem {
    private int itemId;
    private String itemNumber;
    private String itemDesc;
    private int itemClassId;
    private String itemClassName;
    private int baseUomId;
    private String baseUomName;
    private int purchUomId;
    private String purchUomName;
    private BigDecimal standartCost;
    private BigDecimal currentCost;
    private int qtyPurchUom;
    private BigDecimal priceList;
    private int itemCategoryId;
    private String itemCategoryName;
    private int outletId;
    private String outletName;

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDesc() { return itemDesc; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }

    public int getItemClassId() { return itemClassId; }
    public void setItemClassId(int itemClassId) { this.itemClassId = itemClassId; }

    public String getItemClassName() { return itemClassName; }
    public void setItemClassName(String itemClassName) { this.itemClassName = itemClassName; }

    public int getBaseUomId() { return baseUomId; }
    public void setBaseUomId(int baseUomId) { this.baseUomId = baseUomId; }

    public String getBaseUomName() { return baseUomName; }
    public void setBaseUomName(String baseUomName) { this.baseUomName = baseUomName; }

    public int getPurchUomId() { return purchUomId; }
    public void setPurchUomId(int purchUomId) { this.purchUomId = purchUomId; }

    public String getPurchUomName() { return purchUomName; }
    public void setPurchUomName(String purchUomName) { this.purchUomName = purchUomName; }

    public BigDecimal getStandartCost() { return standartCost; }
    public void setStandartCost(BigDecimal standartCost) { this.standartCost = standartCost; }

    public BigDecimal getCurrentCost() { return currentCost; }
    public void setCurrentCost(BigDecimal currentCost) { this.currentCost = currentCost; }

    public int getQtyPurchUom() { return qtyPurchUom; }
    public void setQtyPurchUom(int qtyPurchUom) { this.qtyPurchUom = qtyPurchUom; }

    public BigDecimal getPriceList() { return priceList; }
    public void setPriceList(BigDecimal priceList) { this.priceList = priceList; }

    public int getItemCategoryId() { return itemCategoryId; }
    public void setItemCategoryId(int itemCategoryId) { this.itemCategoryId = itemCategoryId; }

    public String getItemCategoryName() { return itemCategoryName; }
    public void setItemCategoryName(String itemCategoryName) { this.itemCategoryName = itemCategoryName; }

    public int getOutletId() { return outletId; }
    public void setOutletId(int outletId) { this.outletId = outletId; }

    public String getOutletName() { return outletName; }
    public void setOutletName(String outletName) { this.outletName = outletName; }
}
