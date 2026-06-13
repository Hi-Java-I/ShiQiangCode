package com.naiterui.ehp.bs.cms.modules.activity.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.activity.dto.*;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityDataVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupPatientDetailVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityTemplateVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.PrescriptionViewDataVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@DS(DsName.EHP)
public interface ActivityTemplateMapper extends BaseMapper<ActivityTemplate> {

    Page<ActivityTemplateVO> selectActivityTemplateByCondition(@Param("page") IPage<ActivityTemplateVO> page, @Param("query") ActivityTemplateDTO query);

    /**
     * 临观数据分页
     * @return
     * @param page
     * @param activityDataDTO
     */
    Page<ActivityDataVO> selectActivityData(@Param("page") IPage<ActivityDataVO> page,@Param("param") ActivityDataDTO activityDataDTO);

    /**
     * 根据活动id 获取 处方开具数
     * @param collect
     * @return
     */
    List<ActivityDataVO> selectByActivityId(@Param("param") ActivityDataDTO activityDataDTO,@Param("ids")List<Long> collect);

    List<PrescriptionViewDataVO> getPrescriptView(@Param("ew") QueryWrapper<ActivityInfoDTO> entityWrapper);

    List<String> getUserer(@Param("ids")Set<Long> doctorIds);


    List<ActivityGroupPatientDetailVO> getBaseActivityGroupPatientDetailVO(@Param("idList") List<Long> idList);


    List<SurveyDTO> listSurveyDTOtByPatientIdList(@Param("patientIdList") List<Long> patientIdList);

    List<CheckListDTO> listCheckListByPatientIdList(@Param("patientIdList") List<Long> patientIdList, @Param("baseUrl") String baseUrl);

    List<CheckListDTO> listCheckListByPatientId(@Param("patientIdList") List<Long> patientIdList, @Param("startTime") String startTime, @Param("endTime") String endTime);

    List<ActivityDiseaseVO> getActivityDiseaseList(@Param("patientUcId") Long patientUcId, @Param("templateId") Long templateId);
}