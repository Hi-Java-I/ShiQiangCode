package com.drstrong.health.datasync.service.mall.postsale;

import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderFileDO;

import java.util.List;

/**
 * @author huangpeng
 * @description PostsaleOrderFileService
 * @since 2024/1/18
 */

public interface PostsaleOrderFileService {

    Long getIncrementValue();

    void saveOrUpdatePostSaleOrderFile(PostsaleOrderFileDO postsaleOrderFileDO, String postsaleSn);

    void syncPostSaleOrderFileInfo(Long id);

    void updateBatchByPostsaleId(List<Long> postsaleOrderIds);
}
