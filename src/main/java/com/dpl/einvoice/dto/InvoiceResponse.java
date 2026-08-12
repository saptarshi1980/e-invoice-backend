package com.dpl.einvoice.dto;

import com.fasterxml.jackson.databind.JsonNode;

public class InvoiceResponse {

    private String invNo;
    private String ackNo;
    private String ackDate;
    private String irn;
    private String signedQrCode;
    private JsonNode invoice;

    public String getInvNo() {
        return invNo;
    }

    public void setInvNo(String invNo) {
        this.invNo = invNo;
    }

    public String getAckNo() {
        return ackNo;
    }

    public void setAckNo(String ackNo) {
        this.ackNo = ackNo;
    }

    public String getAckDate() {
        return ackDate;
    }

    public void setAckDate(String ackDate) {
        this.ackDate = ackDate;
    }

    public String getIrn() {
        return irn;
    }

    public void setIrn(String irn) {
        this.irn = irn;
    }

    public String getSignedQrCode() {
        return signedQrCode;
    }

    public void setSignedQrCode(String signedQrCode) {
        this.signedQrCode = signedQrCode;
    }

    public JsonNode getInvoice() {
        return invoice;
    }

    public void setInvoice(JsonNode invoice) {
        this.invoice = invoice;
    }
}