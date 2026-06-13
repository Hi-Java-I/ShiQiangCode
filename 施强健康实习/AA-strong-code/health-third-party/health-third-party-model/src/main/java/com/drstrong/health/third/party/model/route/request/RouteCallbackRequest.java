package com.drstrong.health.third.party.model.route.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @description 回调路由常量类
 * @author qiaojie
 **/
@Data
public class RouteCallbackRequest<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private String callbackType;

    private String env;

    private String targetEnv;

    private T request;
}
