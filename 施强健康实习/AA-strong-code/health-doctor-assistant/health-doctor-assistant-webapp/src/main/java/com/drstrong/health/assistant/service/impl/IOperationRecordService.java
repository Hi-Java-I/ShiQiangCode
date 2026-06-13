package com.drstrong.health.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.OperationRecord;
import com.drstrong.health.assistant.model.request.OperationRecordRequest;

import java.util.List;

/**
 * <p>
 * 操作记录标识表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2023-05-23
 */
public interface IOperationRecordService extends IService<OperationRecord> {

    void saveOperationRecord(OperationRecordRequest operationRecordRequest);

    List<OperationRecord> getByOperationBusinessIdAndType(Long operationBusinessId, Integer operationType);

    OperationRecord getLastWorkOrderOperation(Long operationBusinessId);

}
