package com.dpl.einvoice.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Item {

    private String slNo;
    private String prdDesc;
    private String isServc;
    private String hsnCd;
    private Double qty;
    private Double freeQty;
    private String unit;
    private Double unitPrice;
    private Double totAmt;
    private Double discount;
    private Double preTaxVal;
    private Double assAmt;
    private Double gstRt;
    private Double igstAmt;
    private Double cgstAmt;
    private Double sgstAmt;
    private Double cesRt;
    private Double cesAmt;
    private Double stateCesRt;
    private Double stateCesAmt;
    private Double othChrg;
    private Double totItemVal;

    public String getSlNo() {
        return slNo;
    }

    public void setSlNo(String slNo) {
        this.slNo = slNo;
    }

    public String getPrdDesc() {
        return prdDesc;
    }

    public void setPrdDesc(String prdDesc) {
        this.prdDesc = prdDesc;
    }

    public String getIsServc() {
        return isServc;
    }

    public void setIsServc(String isServc) {
        this.isServc = isServc;
    }

    public String getHsnCd() {
        return hsnCd;
    }

    public void setHsnCd(String hsnCd) {
        this.hsnCd = hsnCd;
    }

    public Double getQty() {
        return qty;
    }

    public void setQty(Double qty) {
        this.qty = qty;
    }

    public Double getFreeQty() {
        return freeQty;
    }

    public void setFreeQty(Double freeQty) {
        this.freeQty = freeQty;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getTotAmt() {
        return totAmt;
    }

    public void setTotAmt(Double totAmt) {
        this.totAmt = totAmt;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getPreTaxVal() {
        return preTaxVal;
    }

    public void setPreTaxVal(Double preTaxVal) {
        this.preTaxVal = preTaxVal;
    }

    public Double getAssAmt() {
        return assAmt;
    }

    public void setAssAmt(Double assAmt) {
        this.assAmt = assAmt;
    }

    public Double getGstRt() {
        return gstRt;
    }

    public void setGstRt(Double gstRt) {
        this.gstRt = gstRt;
    }

    public Double getIgstAmt() {
        return igstAmt;
    }

    public void setIgstAmt(Double igstAmt) {
        this.igstAmt = igstAmt;
    }

    public Double getCgstAmt() {
        return cgstAmt;
    }

    public void setCgstAmt(Double cgstAmt) {
        this.cgstAmt = cgstAmt;
    }

    public Double getSgstAmt() {
        return sgstAmt;
    }

    public void setSgstAmt(Double sgstAmt) {
        this.sgstAmt = sgstAmt;
    }

    public Double getCesRt() {
        return cesRt;
    }

    public void setCesRt(Double cesRt) {
        this.cesRt = cesRt;
    }

    public Double getCesAmt() {
        return cesAmt;
    }

    public void setCesAmt(Double cesAmt) {
        this.cesAmt = cesAmt;
    }

    public Double getStateCesRt() {
        return stateCesRt;
    }

    public void setStateCesRt(Double stateCesRt) {
        this.stateCesRt = stateCesRt;
    }

    public Double getStateCesAmt() {
        return stateCesAmt;
    }

    public void setStateCesAmt(Double stateCesAmt) {
        this.stateCesAmt = stateCesAmt;
    }

    public Double getOthChrg() {
        return othChrg;
    }

    public void setOthChrg(Double othChrg) {
        this.othChrg = othChrg;
    }

    public Double getTotItemVal() {
        return totItemVal;
    }

    public void setTotItemVal(Double totItemVal) {
        this.totItemVal = totItemVal;
    }
}