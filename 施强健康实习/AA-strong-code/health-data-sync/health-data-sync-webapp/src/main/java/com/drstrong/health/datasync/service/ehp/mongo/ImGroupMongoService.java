package com.drstrong.health.datasync.service.ehp.mongo;


import com.drstrong.health.datasync.model.ehp.mongo.ImGroup;


/**
 * @description: mongo群组操作
 * @author: zzw
 * @date: 2022-11-09
 */
public interface ImGroupMongoService {

    /**
     * 根据 群主ID 业务ID查询 医患群信息
     */
    ImGroup getGroupByOwnerAndBusinessId(Long owner, String groupBusinessId);
}
