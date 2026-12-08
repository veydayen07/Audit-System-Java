package model;

import java.math.BigDecimal;
import java.sql.Date;

public class DataUsage {
    private int duId;
    private int itemId;
    private int outletId;
    private String itemNumber;
    private String itemDesc;
    private String uomName;
    private String outletName;
    private BigDecimal qty;
    private Date usageDate;

    public int getDuId() { return duId; }
    public void setDuId(int duId) { this.duId = duId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getOutletId() { return outletId; }
    public void setOutletId(int outletId) { this.outletId = outletId; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDesc() { return itemDesc; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }

    public String getUomName() { return uomName; }
    public void setUomName(String uomName) { this.uomName = uomName; }

    public String getOutletName() { return outletName; }
    public void setOutletName(String outletName) { this.outletName = outletName; }

    public BigDecimal getQty() { return qty; }
    public void setQty(BigDecimal qty) { this.qty = qty; }

    public Date getUsageDate() { return usageDate; }
    public void setUsageDate(Date usageDate) { this.usageDate = usageDate; }
}
