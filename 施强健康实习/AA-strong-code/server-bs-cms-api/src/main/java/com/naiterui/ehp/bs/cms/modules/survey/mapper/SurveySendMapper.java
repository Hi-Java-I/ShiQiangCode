package com.naiterui.ehp.bs.cms.modules.survey.mapper;

import java.util.List;

import com.naiterui.ehp.bs.cms.modules.survey.vo.*;
import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySend;
import org.springframework.transaction.annotation.Transactional;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/28 下午2:54
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface SurveySendMapper extends BaseMapper<SurveySend> {

    @Transactional(readOnly = true)
    Page<SendSurveyInfoVO> getPage(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<SurveyVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<SurveySendVO> getSendPage(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<SurveyVO> entityWrapper);

    @Transactional(readOnly = true)
    List<PlanTimesVO> getPlanTimes();

    List<SurveySendVO> getGaugeList(@Param("ew") Wrapper<GaugaParamVO> entityWrapper);
}
