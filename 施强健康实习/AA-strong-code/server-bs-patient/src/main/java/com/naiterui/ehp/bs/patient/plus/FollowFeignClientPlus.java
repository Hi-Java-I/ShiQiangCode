package com.naiterui.ehp.bs.patient.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.model.CommonResponse;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.patient.feign.IFollowFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/3 10:31
 * @ClassName: FollowFeignClientPlus
 * @Description : 疗效服务远程FeignPlus封装类
 */
@Component
@Slf4j
public class FollowFeignClientPlus {

    @Resource
    private IFollowFeignClient followFeignClient;

    public List<FollowUpPlanCardDetailVO> getFollowupPlanCardByIdList(List<Long> follUpCardId) {
        log.info("根据卡片ID列表查询发放卡片状态, follUpCardId:{}", follUpCardId);
        if (CollectionUtil.isEmpty(follUpCardId)) {
            return Lists.newArrayList();
        }
        try {
            CommonResponse<List<FollowUpPlanCardDetailVO>> result = followFeignClient.getFollowupPlanCardByIdList(follUpCardId);
            if (ObjectUtil.isNotNull(result) && ObjectUtil.isNotNull(result.getData()) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("根据卡片ID列表查询发放卡片状态失败，follUpCardId:{}", follUpCardId);
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("根据卡片ID列表查询发放卡片状态报错，follUpCardId:{}, e:", follUpCardId, e);
        }
        return Lists.newArrayList();
    }


    public List<FollowUpPlanCardDetailVO> getFollowupPlanCardListByMedicationScheduleId(Long medicationScheduleId) {
        log.info("根据用药计划id查询卡片列表, medicationScheduleId:{}", medicationScheduleId);
        if (ObjectUtil.isNull(medicationScheduleId)) {
            return Lists.newArrayList();
        }
        try {
            CommonResponse<List<FollowUpPlanCardDetailVO>> result = followFeignClient.getFollowupPlanCardListByMedicationScheduleId(medicationScheduleId);
            if (ObjectUtil.isNotNull(result) && ObjectUtil.isNotNull(result.getData()) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("根据用药计划id查询卡片列表失败，medicationScheduleId:{}", medicationScheduleId);
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("根据用药计划id查询卡片列表报错，medicationScheduleId:{}, e:", medicationScheduleId, e);
        }
        return Lists.newArrayList();
    }

}
