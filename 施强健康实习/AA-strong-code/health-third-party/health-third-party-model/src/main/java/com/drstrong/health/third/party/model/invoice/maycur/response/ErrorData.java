package com.drstrong.health.third.party.model.invoice.maycur.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class ErrorData implements Serializable {

    private String key;

    private String errorCode;

    private String errorMessage;

}
