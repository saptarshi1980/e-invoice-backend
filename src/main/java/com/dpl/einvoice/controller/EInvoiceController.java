package com.dpl.einvoice.controller;

import com.dpl.einvoice.service.EInvoiceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class EInvoiceController {

    private final EInvoiceService eInvoiceService;

    public EInvoiceController(EInvoiceService eInvoiceService) {
        this.eInvoiceService = eInvoiceService;
    }

    @GetMapping("/api/invoices")
    public List<Map<String, Object>> getInvoices(
            @RequestParam String ackDate) {

        return eInvoiceService.getInvoicesByAckDate(ackDate);
    }
}