package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zzw
 * @Date 2022/9/24
 * 工单中心事件类型
 * @see cn.strong.letao.work.order.constants.WorkOrderGroupType（中台）
 **/
@Getter
@Deprecated
@AllArgsConstructor
public enum WorkOrderCenterEventTypeEnum {

    SALE_CHANGE("saleChangeEvent", "销售换绑事件"),
    PRIVATE_MANY_TIMES_NOREPLY("privateManyTimesNoReplyEvent", "私聊多次未回复事件"),
    PRIVATE_NOREPLY("privateNoReplyEvent", "私聊未回复事件"),
    DEAL_EVENT("dealEvent", "处理事件"),
    COMPLETE_EVENT("completeEvent", "工单完成事件"),
    FOLLUP_COINCIDE("followUpCoincideEvent", "随访计划重合事件"),
    FOLLUP_COINCIDE_DISAPPEAR("follUpCoincideDisappearEvent", "重合随访计划消失事件"),
    FOLLUP_CANCEL("follUpCancelEvent", "随访计划取消事件"),
    PRIVATE_BD_REPLY("privateBdReplyEvent", "私聊BD回复事件"),
    PUT_ON_RECORD("buildRecordCreateEvent", "建档工单创建事件"),
    FOLLOWING_REPLY("followingReplyEvent", "疗效跟踪回复事件"),
    WORK_ORDER_TRANSFER("transferEvent", "工单转交事件"),
    DA_CHANGE_SHIFTSTATUS("statusChangeEvent", "医助状态切换事件"),
    PRIVATE_REPLY("privateReplyEvent", "私聊回复事件"),
    UNABLEDEAL_EVENT("unableDealEvent", "工单不处理事件"),
    GUIDE_CONSULT_CREATE_EVENT("guideConsultCreateEvent", "导诊咨询创建事件"),
    FOLLOWING_PUSH_CREATE_EVENT("followingPushCreateEvent", "疗效跟踪(待推送)创建事件"),
    FOLLOWING_CREATE_EVENT("followingCreateEvent", "疗效跟踪(待跟进)创建事件"),
    FOLLOWING_PUSH_COMPLETED_EVENT("followingPushCompletedEvent", "疗效跟踪(待推送)工单 填写完成"),
    COMPLETE_JUDGE_EVENT("completeJudgeEvent", "工单完成有效判定事件"),
    DISTRIBUTE_SAVE_EVENT("distributeSaveEvent", "分配结果保存事件"),
    DISTRIBUTE_ROLLBACK_EVENT("distributeRollbackEvent", "回滚工单到分配池事件"),
    DOCTOR_PRIVATE_REPLY("doctorPrivateChatInvalidEvent", "医生私聊回复事件"),;

    private String value;
    private String desc;
}
