package com.drstrong.health.order.model.response.invoice;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Accessors(chain = true)
@Data
public class NuonuoResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private String status;
    private String msg;
}
