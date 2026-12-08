package model;

import java.math.BigDecimal;

public class Recipe {
    private int resepId;
    private String itemResepCode;
    private String resepDesc;
    private int itemId;
    private String itemNumber;
    private String itemDesc;
    private BigDecimal initialWeight;
    private BigDecimal finalWeight;
    private BigDecimal waste;
    private int uomId;
    private String uomName;
    private BigDecimal qtySold;
    private BigDecimal extQty;

    public int getResepId() { return resepId; }
    public void setResepId(int resepId) { this.resepId = resepId; }

    public String getItemResepCode() { return itemResepCode; }
    public void setItemResepCode(String itemResepCode) { this.itemResepCode = itemResepCode; }

    public String getResepDesc() { return resepDesc; }
    public void setResepDesc(String resepDesc) { this.resepDesc = resepDesc; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDesc() { return itemDesc; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }

    public BigDecimal getInitialWeight() { return initialWeight; }
    public void setInitialWeight(BigDecimal initialWeight) { this.initialWeight = initialWeight; }

    public BigDecimal getFinalWeight() { return finalWeight; }
    public void setFinalWeight(BigDecimal finalWeight) { this.finalWeight = finalWeight; }

    public BigDecimal getWaste() { return waste; }
    public void setWaste(BigDecimal waste) { this.waste = waste; }

    public int getUomId() { return uomId; }
    public void setUomId(int uomId) { this.uomId = uomId; }

    public String getUomName() { return uomName; }
    public void setUomName(String uomName) { this.uomName = uomName; }

    public BigDecimal getQtySold() { return qtySold; }
    public void setQtySold(BigDecimal qtySold) { this.qtySold = qtySold; }

    public BigDecimal getExtQty() { return extQty; }
    public void setExtQty(BigDecimal extQty) { this.extQty = extQty; }
}
