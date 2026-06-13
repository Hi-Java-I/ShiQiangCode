package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.dto.ActivityOrgDTO;
import com.drstrong.health.user.dto.request.ActivityScaleQueryRequest;
import com.drstrong.health.user.dto.request.activity.SurveyDetailRequest;
import com.drstrong.health.user.dto.response.activity.SurveyDetailResponse;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActivityProjectRecordDao extends BaseMapper<ActivityProjectScaleRecordEntity> {
    List<ActivityOrgDTO> selectOrgSacaleCount(@Param("request") ActivityScaleQueryRequest request);

    Page<SurveyDetailResponse> pageQuerySurveyDetail(Page<SurveyDetailResponse> entityPage, @Param("queryParam") SurveyDetailRequest surveyDetailRequest);
}
