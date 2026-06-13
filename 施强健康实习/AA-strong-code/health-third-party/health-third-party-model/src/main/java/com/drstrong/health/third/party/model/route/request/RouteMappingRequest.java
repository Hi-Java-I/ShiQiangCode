package com.drstrong.health.third.party.model.route.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class RouteMappingRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String callbackType;
    private String businessId;
    private String env;
    private String targetEnv;
}
