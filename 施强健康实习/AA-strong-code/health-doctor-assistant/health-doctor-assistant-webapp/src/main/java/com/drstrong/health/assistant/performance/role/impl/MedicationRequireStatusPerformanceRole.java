package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

/**
 * 逻辑待确认
 * 当前续方同意或修改
 */
@Component
@Slf4j
public class MedicationRequireStatusPerformanceRole extends BasePerformanceRole {
    /** 求药回复状态-待处理 */
    public static final int REQUIRE_STATUS_NO_REPLY = 1;
    /** 求药回复状态 -已回复 */
    public static final int REQUIRE_STATUS_ALREADY_REPLY = 2;
    /** 求药回复状态-待支付 */
    public static final int REQUIRE_STATUS_WAIT_REPAY = 3;
    /** 求药回复状态-已通过 */
    public static final int REQUIRE_STATUS_CONFIRM_REPAY = 4;

    /** 求药申请状态-新申请 */
    public static final int APPLY_STATUS_DEFAULT = 0;
    /** 求药申请状态-已续方 */
    public static final int APPLY_STATUS_REPEAT = 1;
    /** 求药申请状态-已暂停用药 */
    public static final int APPLY_STATUS_SUSPEND = 2;
    /** 求药申请状态-自动过期 */
    public static final int APPLY_STATUS_EXPIRE = 3;

    @Resource
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    public boolean reachGoalByStatus(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Collection<Integer> status) {
        Long requireId = info.getMedicationRequireId();
        if (Objects.isNull(requireId)) throw new BusinessException("求药计划为空");
        Result<Integer> statusResult = recomRemoteFeignClient.getStatus(requireId);
        log.info("求药计划状态查询结果 requireId:{} statusResult:{}",requireId,statusResult);
        Integer applyStatus = statusResult.getData();
        super.saveLog(workCompleteMsg,info,applyStatus);
        return status.contains(applyStatus);
    }

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return reachGoalByStatus(workCompleteMsg,info, Collections.singletonList(APPLY_STATUS_REPEAT));
    }
}
