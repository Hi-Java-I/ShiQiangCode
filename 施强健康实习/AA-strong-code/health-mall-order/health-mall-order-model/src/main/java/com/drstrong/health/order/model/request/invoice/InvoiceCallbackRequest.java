package com.drstrong.health.order.model.request.invoice;

import lombok.Data;

import java.io.Serializable;

@Data
public class InvoiceCallbackRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String operater;

    private String content;

    private Boolean isSuccess;

    private String orderno;
}

