package com.drstrong.health.third.party.route.service;

import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;

/**
 * @description 路由服务
 * @author qiaojie
 **/
public interface IRouteService {

    /**
     * 记录环境
     */
    void recordMapping(RouteMappingRequest request);

    /**
     * 获取环境
     * @param key
     * @return 环境
     */
    String getMapping(String key);

    /**
     * 获取有效锁
     * @return
     */
    boolean getValidLock();

}
