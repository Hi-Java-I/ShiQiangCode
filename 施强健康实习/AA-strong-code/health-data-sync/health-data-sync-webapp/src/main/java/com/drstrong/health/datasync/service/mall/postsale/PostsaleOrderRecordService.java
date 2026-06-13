package com.drstrong.health.datasync.service.mall.postsale;

import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderRecordDO;

import java.util.List;

/**
 * @author huangpeng
 * @description PostsaleOrderRecordService
 * @since 2024/1/18
 */

public interface PostsaleOrderRecordService {

    Long getIncrementValue();

    void saveOrUpdatePostsaleOrderRecordInfo(PostsaleOrderRecordDO postsaleOrderRecord, String postsaleSn);

    void noLockSaveOrUpdatePostsaleOrderRecordInfo(PostsaleOrderRecordDO postsaleOrderRecord, String postsaleSn);

    void syncPostsaleOrderRecordInfo(Long id);

    void updateBatchByPostsaleId(List<Long> postsaleOrderIds);
}
