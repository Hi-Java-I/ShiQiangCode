package com.drstrong.health.datasync.service.mall.postsale;

import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderLogDO;

import java.util.List;

/**
 * @author huangpeng
 * @description PostsaleOrderLogService
 * @since 2024/1/18
 */

public interface PostsaleOrderLogService {

    Long getIncrementValue();

    void saveOrUpdatePostsaleOrderLogInfo(PostsaleOrderLogDO postsaleOrderLogDO, String postsaleSn);

    void syncPostsaleOrderLogInfo(Long id);

    void updateBatchByPostsaleId(List<Long> postsaleOrderIds);
}
