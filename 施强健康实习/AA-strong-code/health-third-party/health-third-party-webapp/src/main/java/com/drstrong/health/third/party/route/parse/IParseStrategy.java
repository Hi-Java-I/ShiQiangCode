package com.drstrong.health.third.party.route.parse;


import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;

/**
 * @description 回调解析请求
 * @author qiaojie
 **/
public interface IParseStrategy {

    /**
     * 解析回调请求
     * @param request
     * @return
     */
    String parseRequest (RouteCallbackRequest request);

}
