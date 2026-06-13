package com.naiterui.ehp.bs.cms.modules.activity.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface IRecommendFeignClient {

    /**
     * 获取活动分页列表
     * @param activityInfoDTO
     * @return
     */
    @PostMapping("/inner/activity/getActivityInfoPage")
    PageResult<ActivityInfoBO> getActivityInfoPage(@RequestBody ActivityInfoDTO activityInfoDTO);
}
