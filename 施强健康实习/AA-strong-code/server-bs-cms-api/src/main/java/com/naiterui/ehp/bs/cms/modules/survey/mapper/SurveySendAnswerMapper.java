package com.naiterui.ehp.bs.cms.modules.survey.mapper;

import java.util.List;
import java.util.Set;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySendAnswer;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface SurveySendAnswerMapper extends BaseMapper<SurveySendAnswer> {
	@Transactional(readOnly = true)
	List<SurveySendAnswer> findBySurveySendIds(@Param("surveySendIds") Set<Long> surveySendId);

}
	
