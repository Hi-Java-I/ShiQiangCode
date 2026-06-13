package com.drstrong.health.datasync.service.mall.postsale;

/**
 * @author huangpeng
 * @description DataProcessService
 * @since 2024/1/19
 */

public interface PostsaleDataProcessService {

    void postSaleDataRollback();

    void syncPostSaleSn();
}
