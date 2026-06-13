package com.naiterui.ehp.bs.doctor.fegin.plus;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 活动项目关联feign 装饰
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 13:39 2025/3/12
 * @description ：活动项目关联feign 装饰
 */
@Slf4j
@Component
public class ActivityProjectManageFeignPlus {

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    public ActivityManageInfoResponse getByCode(String projectCode) {
        try {
            Result<ActivityManageInfoResponse> result = activityProjectManageFacade.getByCode(projectCode);
            if (!result.isSuccess()) {
                log.error("获取活动项目失败，projectCode:{},result:{}", projectCode, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("获取活动项目成功，projectCode:{},result:{}", projectCode, result);
            return result.getData();
        }catch (Exception e) {
            log.error("[用户服务调用异常:getByCode]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<Long, String> queryProjectCodeMapByScaleIdList(List<Long> scaleIdList) {
        try {
            Result<Map<Long, String>> result = activityProjectManageFacade.queryProjectCodeMapByScaleIdList(scaleIdList);
            if (!result.isSuccess()) {
                log.error("通过量表ID查询关联项目编码失败，scaleIdList:{},result:{}", scaleIdList, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("通过量表ID查询关联项目编码成功，scaleIdList:{},result:{}", scaleIdList, result);
            return result.getData();
        }catch (Exception e) {
            log.error("[通过量表ID查询关联项目编码异常:queryProjectCodeMapByScaleIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
