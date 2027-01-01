package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Receiving {
    private int receivingId;
    private String popReceiptNumber;
    private String popType;
    private Date receiptDate;
    private String poNumber;
    private String itemNumber;
    private String itemDescription;
    private BigDecimal qtyShipped;
    private BigDecimal qtyInvoiced;
    private String uOfM;
    private BigDecimal unitCost;
    private BigDecimal extendedCost;
    private String vendorId;
    private String vendorName;
    private String postingStatus;
    private String postedUserId;
    private String itemClassCode;
    private String clasFlag;
    private String itemCategory;
    private BigDecimal qtyUom;
    private String outlet;
    private BigDecimal qtyReturn;

    public int getReceivingId() { return receivingId; }
    public void setReceivingId(int receivingId) { this.receivingId = receivingId; }

    public String getPopReceiptNumber() { return popReceiptNumber; }
    public void setPopReceiptNumber(String popReceiptNumber) { this.popReceiptNumber = popReceiptNumber; }

    public String getPopType() { return popType; }
    public void setPopType(String popType) { this.popType = popType; }

    public Date getReceiptDate() { return receiptDate; }
    public void setReceiptDate(Date receiptDate) { this.receiptDate = receiptDate; }

    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String poNumber) { this.poNumber = poNumber; }

    public String getItemNumber() { return itemNumber; }
    public void setItemNumber(String itemNumber) { this.itemNumber = itemNumber; }

    public String getItemDescription() { return itemDescription; }
    public void setItemDescription(String itemDescription) { this.itemDescription = itemDescription; }

    public BigDecimal getQtyShipped() { return qtyShipped; }
    public void setQtyShipped(BigDecimal qtyShipped) { this.qtyShipped = qtyShipped; }

    public BigDecimal getQtyInvoiced() { return qtyInvoiced; }
    public void setQtyInvoiced(BigDecimal qtyInvoiced) { this.qtyInvoiced = qtyInvoiced; }

    public String getUOfM() { return uOfM; }
    public void setUOfM(String uOfM) { this.uOfM = uOfM; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public BigDecimal getExtendedCost() { return extendedCost; }
    public void setExtendedCost(BigDecimal extendedCost) { this.extendedCost = extendedCost; }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getPostingStatus() { return postingStatus; }
    public void setPostingStatus(String postingStatus) { this.postingStatus = postingStatus; }

    public String getPostedUserId() { return postedUserId; }
    public void setPostedUserId(String postedUserId) { this.postedUserId = postedUserId; }

    public String getItemClassCode() { return itemClassCode; }
    public void setItemClassCode(String itemClassCode) { this.itemClassCode = itemClassCode; }

    public String getClasFlag() { return clasFlag; }
    public void setClasFlag(String clasFlag) { this.clasFlag = clasFlag; }

    public String getItemCategory() { return itemCategory; }
    public void setItemCategory(String itemCategory) { this.itemCategory = itemCategory; }

    public BigDecimal getQtyUom() { return qtyUom; }
    public void setQtyUom(BigDecimal qtyUom) { this.qtyUom = qtyUom; }

    public String getOutlet() { return outlet; }
    public void setOutlet(String outlet) { this.outlet = outlet; }

    public BigDecimal getQtyReturn() { return qtyReturn; }
    public void setQtyReturn(BigDecimal qtyReturn) { this.qtyReturn = qtyReturn; }

    private Integer outletId;
    public Integer getOutletId() { return outletId; }
    public void setOutletId(Integer outletId) { this.outletId = outletId; }
}
