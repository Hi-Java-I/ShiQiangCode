package com.drstrong.health.datasync.service.mall.postsale;

import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description PostsaleOrderItemService
 * @since 2024/1/18
 */

public interface PostsaleOrderItemService {

    Long getIncrementValue();

    void saveOrUpdatePostsaleOrderItemInfo(PostsaleOrderItemDO postsaleOrderItemDO, String postsaleSn);

    void syncPostsaleOrderItemInfo(Long id);

    void updateBatchByPostsaleId(List<Long> postsaleOrderIds);

    List<PostsaleOrderItemDO> getByPostsaleSnList(Set<String> postsaleSnList);

    List<PostsaleOrderItemDO> getByPostsaleSn(String postsaleSn);

    void saveBatch(List<PostsaleOrderItemDO> postsaleOrderItemDoList);
}
