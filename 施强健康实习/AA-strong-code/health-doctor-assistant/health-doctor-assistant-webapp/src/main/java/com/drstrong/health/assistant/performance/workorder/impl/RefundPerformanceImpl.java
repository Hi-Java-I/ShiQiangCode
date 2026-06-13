package com.drstrong.health.assistant.performance.workorder.impl;

import cn.hutool.core.lang.Assert;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.IFollowFeignClient;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.constant.FollowUpConstant;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.postsale.constants.PostsaleConstants;
import com.drstrong.health.postsale.constants.old.PostsaleStatusEnum;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 退款工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.REFUND
 */
@Slf4j
@Component
public class RefundPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Resource
    private IFollowFeignClient followFeignClient;

    @Resource
    private PostsaleManageFacade postsaleManageFacade;


    /**
     * 售后单状态变为已取消
     * <p>
     * 或
     * <p>
     * 对应随访计划状态变为已结束/已取消
     * 计划状态 0：未开始 1：进行中 2：已结束 3: 已取消
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Assert.isTrue(info.getAfterSaleNumber() != null || info.getFollUpPlanId() != null, () -> new BusinessException("售后工单 有效工单判断 获取信息失败"));
        if (info.getFollUpPlanId() != null) {
            CommonResponse<Integer> status = followFeignClient.getStatusById(info.getFollUpPlanId());
            // 对应随访计划状态变为已结束/已取消 则返回有效
            if (Objects.equals(status.getData(), FollowUpConstant.PLAN_STATUS_CANCEL) || Objects.equals(status.getData(), FollowUpConstant.PLAN_STATUS_END))
                return Boolean.TRUE;
        }
        // 判断售后单是否变为已取消
        if (info.getAfterSaleNumber() != null) {
            ResultVO<Integer> statusResult = postsaleManageFacade.getPostsaleStatus(info.getAfterSaleNumber());
            if (Boolean.TRUE.equals(PostsaleConstants.isB2cPostsaleBySn(info.getAfterSaleNumber())) && Objects.equals(statusResult.getData(), PostsaleStatusEnum.CANCELLED.getCode()))
                return Boolean.TRUE;
            if (Boolean.FALSE.equals(PostsaleConstants.isB2cPostsaleBySn(info.getAfterSaleNumber())) && Objects.equals(statusResult.getData(), com.drstrong.health.postsale.constants.PostsaleStatusEnum.CANCELLED.getCode()))
                return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.REFUND.getCode(), this);
    }
}
