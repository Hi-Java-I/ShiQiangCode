package com.drstrong.health.order.model.request.invoice;

import lombok.Data;

import java.io.Serializable;

@Data
public class InvoiceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String content;

    private String orderSn;

    private Integer agencyId;

}

