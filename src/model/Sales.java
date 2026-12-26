package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Sales {
    private int salesId;
    private String noInvoice;
    private String itemNumber;
    private String itemDescription;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal extendedPrice;
    private Date tanggal;

    public int getSalesId() { return salesId; }
    public void setSalesId(int salesId) { this.salesId = salesId; }

    public String getNoInvoice() { return noInvoice; }
    public void setNoInvoice(String noInvoice) { this.noInvoice = noInvoice; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDescription() { return itemDescription; }
    public void setItemDescription(String itemDescription) { this.itemDescription = itemDescription; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getExtendedPrice() { return extendedPrice; }
    public void setExtendedPrice(BigDecimal extendedPrice) { this.extendedPrice = extendedPrice; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    private Integer outletId;
    public Integer getOutletId() { return outletId; }
    public void setOutletId(Integer outletId) { this.outletId = outletId; }
}
