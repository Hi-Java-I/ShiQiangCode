package com.naiterui.ehp.bs.cms.modules.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupCaseUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupEffectiveUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupListDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupRemoveDTO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupInfoVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupPatientDetailVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * 临观分组详情表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2023-4-14
 */
public interface IActivityGroupPatientDetailService extends IService<ActivityGroupPatientDetail> {

    PageResult<ActivityGroupInfoVO> listActivityGroup(ActivityGroupListDTO request);

    void exportActivityGroup(ActivityGroupListDTO request, HttpServletResponse response);

    ActivityGroupPatientDetailVO detail(Long activityGroupPatientDetailId);

    List<ActivityGroupPatientDetailVO> detail(List<Long> activityGroupPatientDetailIdList);

    void statusEffectiveUpdate(ActivityGroupEffectiveUpdateDTO activityGroupEffectiveUpdateDTO);

    void statusCaseUpdate(ActivityGroupCaseUpdateDTO activityGroupCaseUpdateDTO);

    void statusGroupRemove(ActivityGroupRemoveDTO activityGroupRemoveDTO);

    com.drstrong.health.common.model.PageResult<ActivityDiseaseVO> getActivityDiseasePage(Long patientUcId, Integer pageNo, Integer pageSize);
}
