package com.drstrong.health.im.service.mongo;

import com.drstrong.health.im.domain.mongo.BatchSendMsgRecord;
import com.drstrong.health.imapi.domain.dto.QueryBatchSendMsgDTO;
import com.drstrong.health.imapi.domain.vo.BatchSendMsgRecordVO;
import com.mongodb.client.result.UpdateResult;

import java.util.List;

/**
 * @description: 批量发送消息
 * @author: xushaohua
 * @date: 2022-9-8
 */
public interface IBatchSendMsgRecordMongoService {


    long countByRequestSerialNum(String requestSerialNum);

    long countBySerialNumAndGroupIdAndStatus(String requestSerialNum, String groupId, int sendStatus, Integer msgType);

    void batchSaveRecord(List<BatchSendMsgRecord> records);

    UpdateResult updateSendStatusBySerialNumAndGroupId(String requestSerialNum, String groupId, int sendStatus, Integer msgType, String msgId);

    List<BatchSendMsgRecord> getByMinCreatedAtAndNeStatusAndLimit(int sendStatus, long minTimestamp, int limitNum);

    long countAlreadySendByRequestSerialNum(String requestSerialNum, int sendStatus);


    List<BatchSendMsgRecord> getRecordBySerialNum(String requestSerialNum);

    void updateById(String id, Integer sendStatus, String msgId);

    List<BatchSendMsgRecord> getBatchSendMsgRecord(QueryBatchSendMsgDTO request);

}
