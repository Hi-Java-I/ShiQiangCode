package com.naiterui.ehp.bs.doctor.dao.impl;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IPlanSendDao;
import com.naiterui.ehp.bs.doctor.domain.PlanSend;
import com.naiterui.ehp.bs.doctor.vo.survey.PatientSurveyVO;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午9:01
 * @since 1.0.0
 */
@Repository
public class PlanSendDaoImpl extends DefaultBaseDaoImpl<PlanSend, Long> implements IPlanSendDao {

    @Override
    public Page<PlanSend> getPlanSendPage(Long doctorId, Long patientId, Integer page, Integer size) {
        String hql = " from PlanSend where doctorId=? and patientId=? and (type = 1 or type = 2) order by createdAt desc ";
        return super.pagedQuery(hql, page, size, doctorId, patientId);
    }

    @Override
    public List<PatientSurveyVO> getPatientSurvey(String planSendIds) {
        String sql = "SELECT " +
                "dp.id planSendId, " +
                "ds.writing_at writingAt, " +
                "ds.send_at sendAt, " +
                "s.NAME surveyName " +
                "FROM " +
                "dr_plan_send dp " +
                "LEFT JOIN dr_survey_send ds ON dp.id = ds.plan_send_id " +
                "LEFT JOIN dr_survey s ON ds.survey_id = s.id " +
                "WHERE " +
                "dp.id IN ( ? )";
        List<PatientSurveyVO> result = super.sqlQuery2Bean(PatientSurveyVO.class, sql, planSendIds);
        return result;
    }

    @Override
    public Date getMaxSendAtByPlanSendId(Long planSendId) {
        String sql = "select max(send_at) from dr_survey_send where plan_send_id=?";
        List<Date> idList = (List<Date>) super.getSQLQuery(sql, planSendId).list();
        if (CollectionUtils.isNotEmpty(idList)) {
            return idList.get(0);
        }
        return null;
    }

    @Override
    public Date getMaxWritingAtByPlanSendId(Long planSendId) {
        String sql = "select max(writing_at) from dr_survey_send where plan_send_id=?";
        List<Date> idList = (List<Date>) super.getSQLQuery(sql, planSendId).list();
        if (CollectionUtils.isNotEmpty(idList)) {
            return idList.get(0);
        }
        return null;
    }

    @Override
    public Integer getMaxNumberByPlanSendId(Long planSendId) {
        String sql = "select max(plan_number) from dr_survey_send where plan_send_id=? and send_at > 0";
        List<Integer> idList = (List<Integer>) super.getSQLQuery(sql, planSendId).list();
        if (CollectionUtils.isNotEmpty(idList)) {
            return idList.get(0);
        }
        return 0;
    }

    @Override
    public Integer getCountWritingNumByPlanSendId(Long planSendId) {
        String sql = "select count(1) from dr_survey_send where plan_send_id=? and writing_at is not null";
        List<Integer> idList = (List<Integer>) super.getSQLQuery(sql, planSendId).list();
        if (CollectionUtils.isNotEmpty(idList)) {
            return Integer.parseInt(idList.get(0) + "");
        }
        return 0;
    }

    @Override
    public Integer getCountTimesByPlanId(Long planId) {
        String sql = "select count(1) from  dr_plan_time where plan_id=?";
        List<Integer> idList = (List<Integer>) super.getSQLQuery(sql, planId).list();
        if (CollectionUtils.isNotEmpty(idList)) {
            return Integer.parseInt(idList.get(0) + "");
        }
        return 0;
    }

    @Override
    public List<BigInteger> getSessionClosePlanSendId(Long sessionId) {
        String sql = "select t.id id From dr_plan_send t join dr_plan dp on t.plan_id = dp.id where t.session_id = ? and dp.type = 1";
        List<BigInteger> planSendId = (List<BigInteger>) super.getSQLQuery(sql, sessionId).list();
        return planSendId;
    }

    @Override
    public List<BigInteger> getOrderReceivePlanSendId(Long sessionId) {
        String sql = "select t.id id From dr_plan_send t join dr_plan dp on t.plan_id = dp.id where t.session_id = ? and dp.type = 2";
        List<BigInteger> planSendId = (List<BigInteger>) super.getSQLQuery(sql, sessionId).list();
        return planSendId;
    }
}
