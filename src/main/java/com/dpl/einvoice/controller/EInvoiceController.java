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

    public EInvoiceController(
            EInvoiceService eInvoiceService) {

        this.eInvoiceService = eInvoiceService;
    }

    // ============================================================
    // GET INVOICES BY ACK DATE
    // ============================================================

    @GetMapping("/api/invoices")
    public List<Map<String, Object>> getInvoices(
            @RequestParam(required = false) String ackDate,
            @RequestParam(required = false) String invNo) {

        if (invNo != null && !invNo.trim().isEmpty()) {

            Map<String, Object> invoice =
                    eInvoiceService.getInvoiceByInvNo(invNo);

            if (invoice == null) {
                return List.of();
            }

            return List.of(invoice);
        }

        if (ackDate != null && !ackDate.trim().isEmpty()) {

            return eInvoiceService
                    .getInvoicesByAckDate(ackDate);
        }

        throw new IllegalArgumentException(
                "Either ackDate or invNo must be provided."
        );
    }
}

//package com.dpl.einvoice.controller;
//
//import com.dpl.einvoice.service.EInvoiceService;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//import java.util.Map;
//
//@RestController
//public class EInvoiceController {
//
//    private final EInvoiceService eInvoiceService;
//
//    public EInvoiceController(
//            EInvoiceService eInvoiceService) {
//
//        this.eInvoiceService = eInvoiceService;
//    }
//
//    @GetMapping("/api/invoices")
//    public List<Map<String, Object>> getInvoices(
//            @RequestParam String ackDate) {
//
//        return eInvoiceService.getInvoicesByAckDate(
//                ackDate
//        );
//    }
//
//    @GetMapping("/api/invoices/by-type")
//    public List<Map<String, Object>> getInvoicesByType(
//            @RequestParam String ackDate,
//            @RequestParam String invoiceType) {
//
//        return eInvoiceService.getInvoicesByAckDateAndType(
//                ackDate,
//                invoiceType
//        );
//    }
//}