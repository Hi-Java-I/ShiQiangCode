package com.naiterui.ehp.bs.cms.modules.survey.mapper;

import java.util.List;
import java.util.Set;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveyDepartment;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveyDepartmentVO;
import org.springframework.transaction.annotation.Transactional;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:53
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface SurveyDepartmentMapper extends BaseMapper<SurveyDepartment> {

    public Long insertSurveyDepartment(@Param("department") SurveyDepartment department);
    
    void deleteBySurveyId(@Param("surveyId") Long surveyId);

    @Transactional(readOnly = true)
	List<SurveyDepartmentVO> getDepartmentsBySurveyIds(@Param("surveyIds") Set<Long> surveyIds);

	int insertBatch(@Param("surveyDepartments") List<SurveyDepartment> surveyDepartments);
    
}
