package com.naiterui.ehp.bs.cms.modules.survey.mapper;

import java.util.List;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.survey.entity.PlanTime;
import org.springframework.transaction.annotation.Transactional;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:52
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface PlanTimeMapper extends BaseMapper<PlanTime> {

    @Transactional(readOnly = true)
    List<PlanTime> getPlanTimeByPlanId(Long planId);
}
