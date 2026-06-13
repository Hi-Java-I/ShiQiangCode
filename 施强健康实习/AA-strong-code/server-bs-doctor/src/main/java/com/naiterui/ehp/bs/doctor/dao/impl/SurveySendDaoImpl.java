package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.doctor.vo.survey.GaugeQueryVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.ISurveySendDao;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午9:00
 * @since 1.0.0
 */
@Repository
public class SurveySendDaoImpl extends DefaultBaseDaoImpl<SurveySend, Long> implements ISurveySendDao {

    @Override
    public List<SurveySend> findBySessionIdAndPlanSendId(Long sessionId, Long planSendId) {
        String hql = " from SurveySend where sessionId = ? and planSendId = ? order by planNumber asc";
        return super.find(hql, sessionId, planSendId);
    }

    @Override
    public List<SurveySend> findBySessionIdAndPlanId(Long sessionId, Long planId) {
        String hql = " from SurveySend where sessionId = ? and planId = ? order by created_at asc";
        List<SurveySend> surveySends = super.find(hql, sessionId, planId);
        return surveySends;
    }

    @Override
    public List<SurveySend> getSurveySendList(Long planSendId) {
        String hql = "from SurveySend where planSendId = ?";
        return super.find(hql, planSendId);
    }
    
	@Override
	public Page<SurveySend> findByDoctorIdAndStatusAndBusinessId(Long doctorId, Integer status, int page, int num) {
		String hql = "from SurveySend where doctorId = ? and status = ? and survey_shape != 1";
		if (SurveySend.STATUS_GUIDED.equals(status)) {
			hql += " order by guideAt desc";
		} else {
			hql += " order by id desc";
		}
        return super.pagedQuery(hql, page, num, doctorId, status);
	}

	@Override
	public List<SurveySend> findByPatientIdAndSurveyId(Long patientId, Long surveyId) {
		String hql = "from SurveySend where patientId = ? and surveyId = ? order by sendAt desc";
        return super.find(hql, patientId, surveyId);
	}

	@Override
	public List<SurveySend> findRecentByPatientIdAndSurveyIdList(Long patientId, List<Long> surveyIds) {
		if (CollUtil.isNotEmpty(surveyIds)) {
			String ids = StringUtils.collectionToCommaDelimitedString(surveyIds);
			String hql = "from SurveySend where patientId = ? and surveyId in (" + ids + ") and sendAt > 0 order by sendAt desc";
			return super.find(hql, patientId);
		}
		return new ArrayList<>();
	}

	@Override
	public Page<SurveySend> findByDoctorIdAndPatientId(Long doctorId, Long patientId, int page, int num) {
		if (doctorId != null) {
			String hql = "from SurveySend where doctorId = ? and patientId = ? order by id desc";
			return super.pagedQuery(hql, page, num, doctorId, patientId);
		}
		String hql = "from SurveySend where patientId = ? order by id desc";
		return super.pagedQuery(hql, page, num, patientId);
	}

	@Override
	public Page<SurveySend> findByDoctorIdAndUcPatientIdPatientMerge(GaugeQueryVO gaugeQueryVO, Long ucPatientId, int page, int num) {
    	if (gaugeQueryVO.getRecomId() != null){
			String hql = "from SurveySend where survey_shape != 1 and doctorId = ? and ucPatientId = ? and recomId = ? and onLine = ? order by id desc";
			return super.pagedQuery(hql, page, num, gaugeQueryVO.getDoctorId(), ucPatientId,gaugeQueryVO.getRecomId(),gaugeQueryVO.getOnLine());
		}
		if (gaugeQueryVO.getDoctorId() != null) {
			String hql = "from SurveySend where survey_shape != 1 and doctorId = ? and ucPatientId = ? order by id desc";
			return super.pagedQuery(hql, page, num, gaugeQueryVO.getDoctorId(), ucPatientId);
		}
		String hql = "from SurveySend where survey_shape != 1 and ucPatientId = ? order by id desc";
		return super.pagedQuery(hql, page, num, ucPatientId);
	}


	@Override
	public Long countBusinessSendByDoctorIdAndStatus(Long doctorId, Integer status) {
		String sql = "select count(*) from dr_survey_send where doctor_id = ? and status = ? and business_id > 0";
		return super.getSqlCount(sql, doctorId, status);
	}

	@Override
	public List<SurveySend> findByIds(Set<Long> surveySendIds) {
		if (!CollectionUtils.isEmpty(surveySendIds)) {
			String ids = StringUtils.collectionToCommaDelimitedString(surveySendIds);
			String hql = "from SurveySend where id in (" + ids + ")";
			return super.find(hql);
		}
		return Collections.emptyList();
	}


	@Override
	public Long countBySurveyIdAndSessionIdAndRecomId(Long surveyId, Long sessionId, Long recomId) {
		String sql = "select count(*) from dr_survey_send where survey_id = ? and session_id = ? and recom_id = ?";
		return super.getSqlCount(sql, surveyId, sessionId, recomId);
	}

	@Override
	@Transactional(readOnly = true)
	public Map<Long, Long> findSurveySendCountByUcDoctorId(Long ucDoctorId) {
		String sql = "SELECT survey_id, COUNT(*) as send_count FROM dr_survey_send WHERE uc_doctor_id = ? AND send_person_type = 2 GROUP BY survey_id";

		// 使用基类可能提供的查询方法
		List<Object[]> resultList = super.findBySQLQuery(sql, ucDoctorId);

		Map<Long, Long> sendCountMap = Maps.newHashMap();
		if (ObjectUtil.isNotNull(resultList)) {
			for (Object[] result : resultList) {
				Long surveyId = Long.valueOf(String.valueOf(result[0]));
				Long count = Long.valueOf(String.valueOf(result[1]));
				sendCountMap.put(surveyId, count);
			}
		}

		return sendCountMap;
	}
}
