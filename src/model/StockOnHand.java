package model;

import java.math.BigDecimal;
import java.sql.Date;

public class StockOnHand {
    private int sohId;
    private int itemId;
    private int outletId;
    private String itemNumber;
    private String itemDesc;
    private String outletName;
    private BigDecimal qty;
    private Date dateSoh;

    public int getSohId() { return sohId; }
    public void setSohId(int sohId) { this.sohId = sohId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getOutletId() { return outletId; }
    public void setOutletId(int outletId) { this.outletId = outletId; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDesc() { return itemDesc; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }

    public String getOutletName() { return outletName; }
    public void setOutletName(String outletName) { this.outletName = outletName; }

    public BigDecimal getQty() { return qty; }
    public void setQty(BigDecimal qty) { this.qty = qty; }

    public Date getDateSoh() { return dateSoh; }
    public void setDateSoh(Date dateSoh) { this.dateSoh = dateSoh; }
}
