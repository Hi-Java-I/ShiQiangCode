package com.drstrong.health.order.model.request.invoice;

import lombok.Data;

import java.io.Serializable;

@Data
public class MaycurInvoiceCallBackRequest implements Serializable {

    private static final long serialVersionUID = -8209637713347503751L;

    private MaycurCallBackParam calloutParams;

    private String orderSn;

    private String bizCode;
}
