package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.Plan;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyVO;

/**
 * <pre>
 * 随访计划DAO
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午7:22
 * @since 1.0.0
 */
public interface IPlanDao extends IEntityDao<Plan, Long> {

    Plan getByDoctorIdAndId(Long id, Long doctorId);

    void deletePlanDayByPlanId(Long planId);

    List<Plan> getPlanByDoctorId(Long doctorId);

    List<SurveyVO> getSurveyByDepartmentAndKeyword(Integer departmentId, String keyword);

    public List<Plan> findByName(String name, Long doctorId);

    public List<Plan> findByNameAndDoctorIdAndNotId(String name, Long doctorId, Long id);

    List<Plan> getPlanByParentId(Long id);
}
