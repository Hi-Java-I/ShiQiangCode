package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.entity.DaPatientReplyWorkOrderRelationEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 患者回复工单关联表 服务类
 * </p>
 *
 * @author liping
 * @since 2023-11-30
 */
public interface IDaPatientReplyWorkOrderRelationService extends IService<DaPatientReplyWorkOrderRelationEntity> {

    Set<Long> queryNotDelReplySet();

    List<Long> queryPatientReplyByWorkOrderIdList(List<Long> workOrderIdList);

    void checkAndDealPatientReplyRelation(String groupId, Integer groupType, List<Long> workOrderIdList, Date replyTime);

    void delReplyByWorkOrderIdList(List<Long> workOrderIdList);

}
