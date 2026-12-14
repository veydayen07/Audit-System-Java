package model;

import java.math.BigDecimal;
import java.sql.Date;

public class AuditVisit {
    private int auditId;
    private int outletId;
    private String outletName;
    private String itemNumber;
    private String itemDesc;
    private String baseUomName;
    private int qtyPurchUom;
    private Date periodeBulan;
    private Date periodeStart;
    private Date periodeEnd;
    private BigDecimal endBalance;
    private BigDecimal receiving;
    private BigDecimal sales;
    private BigDecimal qtyPemakaian;
    private BigDecimal qtyWaste;
    private BigDecimal sohSystem;
    private BigDecimal auditQty;

    public int getAuditId() { return auditId; }
    public void setAuditId(int auditId) { this.auditId = auditId; }

    public int getOutletId() { return outletId; }
    public void setOutletId(int outletId) { this.outletId = outletId; }

    public String getOutletName() { return outletName; }
    public void setOutletName(String outletName) { this.outletName = outletName; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDesc() { return itemDesc; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }

    public String getBaseUomName() { return baseUomName; }
    public void setBaseUomName(String baseUomName) { this.baseUomName = baseUomName; }

    public int getQtyPurchUom() { return qtyPurchUom; }
    public void setQtyPurchUom(int qtyPurchUom) { this.qtyPurchUom = qtyPurchUom; }

    public Date getPeriodeBulan() { return periodeBulan; }
    public void setPeriodeBulan(Date periodeBulan) { this.periodeBulan = periodeBulan; }

    public Date getPeriodeStart() { return periodeStart; }
    public void setPeriodeStart(Date periodeStart) { this.periodeStart = periodeStart; }

    public Date getPeriodeEnd() { return periodeEnd; }
    public void setPeriodeEnd(Date periodeEnd) { this.periodeEnd = periodeEnd; }

    public BigDecimal getEndBalance() { return endBalance; }
    public void setEndBalance(BigDecimal endBalance) { this.endBalance = endBalance; }

    public BigDecimal getReceiving() { return receiving; }
    public void setReceiving(BigDecimal receiving) { this.receiving = receiving; }

    public BigDecimal getSales() { return sales; }
    public void setSales(BigDecimal sales) { this.sales = sales; }

    public BigDecimal getQtyPemakaian() { return qtyPemakaian; }
    public void setQtyPemakaian(BigDecimal qtyPemakaian) { this.qtyPemakaian = qtyPemakaian; }

    public BigDecimal getQtyWaste() { return qtyWaste; }
    public void setQtyWaste(BigDecimal qtyWaste) { this.qtyWaste = qtyWaste; }

    public BigDecimal getSohSystem() { return sohSystem; }
    public void setSohSystem(BigDecimal sohSystem) { this.sohSystem = sohSystem; }

    public BigDecimal getAuditQty() { return auditQty; }
    public void setAuditQty(BigDecimal auditQty) { this.auditQty = auditQty; }
}
