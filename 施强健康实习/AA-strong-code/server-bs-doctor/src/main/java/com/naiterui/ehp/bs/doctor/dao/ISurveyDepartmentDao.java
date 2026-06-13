package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.Survey;
import com.naiterui.ehp.bs.doctor.domain.SurveyDepartment;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/28 下午5:55
 * @since 1.0.0
 */
public interface ISurveyDepartmentDao extends IEntityDao<SurveyDepartment, Long> {

    /**
     * 根据量表ID查询关联科室IDList
     *
     * @param surveyIds 量表ID列表
     * @return
     */
    Map<Long, List<Integer>> findSurveyDepartmentMap(List<Long> surveyIds);

    /**
     * 查询所有的量表关联的科室ID
     *
     * @return
     */
    List<Integer> findAllSurveyDepartmentIds();
}
