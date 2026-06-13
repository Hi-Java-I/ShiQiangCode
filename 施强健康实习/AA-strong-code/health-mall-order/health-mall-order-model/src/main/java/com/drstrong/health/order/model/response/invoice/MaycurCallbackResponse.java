package com.drstrong.health.order.model.response.invoice;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class MaycurCallbackResponse implements Serializable {

    private static final long serialVersionUID = 3523124417029753284L;

    private Boolean success;

    private String message;
}
