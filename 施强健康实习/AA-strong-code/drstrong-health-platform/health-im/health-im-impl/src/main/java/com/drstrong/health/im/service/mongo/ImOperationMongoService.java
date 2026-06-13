package com.drstrong.health.im.service.mongo;

import com.drstrong.health.im.domain.mongo.ImOperationRecord;

/**
 * @description: mongo相关操作  环信操作记录
 * @author: xushaohua
 * @date: 2021-9-8
 */
public interface ImOperationMongoService {

    /**
     * 保存
     * @param record
     */
    void save(ImOperationRecord record);

    /**
     * 更新状态为完成
     * @param uuid
     */
    void updateStatus(String uuid);
    void insertRecord(ImOperationRecord record);
}
