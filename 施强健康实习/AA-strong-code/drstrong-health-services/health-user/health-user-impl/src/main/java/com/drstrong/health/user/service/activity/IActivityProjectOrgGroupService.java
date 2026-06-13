package com.drstrong.health.user.service.activity;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.vo.activity.ActivityProjectGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgGroupSimpleVO;

import java.util.List;

/**
 * @ClassName ObservationActivityGroupService
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/13 9:50
 */
public interface IActivityProjectOrgGroupService {

    ActivityProjectOrgGroupSimpleVO getGroupById(Long id);

    ActivityProjectGroupDetailVO getActivityGroupDetail(Long id);

    PageResult<ActivityProjectOrgGroupSimpleVO> getActivityGroupByProjectCode(String projectCode, Integer pageNum, Integer pageSize);

    /**
     * 根据项目code查临观组信息
     * @param projectCode  项目code
     * @return  临观组信息
     */
    List<ActivityProjectOrgGroupSimpleVO> getGroupInfoByProjectCode(String projectCode);

    /**
     * 根据临观组id获取随访阶段
     * @param activityGroupId 临观组id
     * @return  阶段数
     */
    Integer getGroupPhaseCount(Long activityGroupId);
}
