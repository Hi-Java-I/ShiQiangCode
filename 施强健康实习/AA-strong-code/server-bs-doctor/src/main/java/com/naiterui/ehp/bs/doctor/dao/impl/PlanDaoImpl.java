package com.naiterui.ehp.bs.doctor.dao.impl;

import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPlanDao;
import com.naiterui.ehp.bs.doctor.domain.Plan;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <pre>
 * 随访计划相关DAO
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午7:23
 * @since 1.0.0
 */
@Repository
public class PlanDaoImpl extends DefaultBaseDaoImpl<Plan, Long> implements IPlanDao {

    @Override
    public Plan getByDoctorIdAndId(Long id, Long doctorId) {
        String hql = " from Plan where id=? and doctorId=?";
        List<Plan> planList = super.find(hql, id, doctorId);
        if (null != planList && planList.size() > 0) {
            return planList.get(0);
        }
        return null;
    }

    @Override
    public void deletePlanDayByPlanId(Long planId) {
        String sql = "delete from dr_plan_time where plan_id = ?";
        super.executeSQL(sql, planId);
    }

    @Override
    public List<Plan> getPlanByDoctorId(Long doctorId) {
        String hql = " from Plan where doctorId = ? and available = ? and parent_id = ?";
        return super.find(hql, doctorId, true, YesNoEnum.NO.getValue());
    }

    @Override
    public List<Plan> findByName(String name, Long doctorId) {
        String hql = " from Plan where name = ? and doctorId = ? and available = ? and parent_id = ?";
        return super.find(hql, name, doctorId, true, YesNoEnum.NO.getValue());
    }

    @Override
    public List<Plan> findByNameAndDoctorIdAndNotId(String name, Long doctorId, Long id) {
        String hql = " from Plan where name = ? and doctorId = ? and id <> ? and available = ? and parent_id = ?";
        return super.find(hql, name, doctorId, id, true, YesNoEnum.NO.getValue());
    }

    @Override
    public List<Plan> getPlanByParentId(Long id) {
        String hql = " from Plan where available = ? and (parentId = ? or id = ?)";
        return super.find(hql, true, id, id);
    }

    @Override
    public List<SurveyVO> getSurveyByDepartmentAndKeyword(Integer departmentId, String keyword) {
        String sql = "select s.id id, s.name name, s.url url, s.survey_shape surveyShape, s.clinical_flag clinicalFlag from dr_survey s where s.id in (select survey_id from dr_survey_department where " +
                "department_id = ? ) and s.available = 1  and s.type = 1";
        if (!StringUtils.isEmpty(keyword)){
            sql += " and s.name like ? order by s.sort desc";
            return super.sqlQuery2Bean(SurveyVO.class, sql, departmentId,"%" + keyword + "%");
        }else{
            sql += " order by s.sort desc";
        }
        return super.sqlQuery2Bean(SurveyVO.class, sql, departmentId);
    }
}
