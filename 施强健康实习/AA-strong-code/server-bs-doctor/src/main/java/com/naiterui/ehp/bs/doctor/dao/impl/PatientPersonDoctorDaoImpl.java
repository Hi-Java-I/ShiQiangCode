package com.naiterui.ehp.bs.doctor.dao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.domain.PatientPersonDoctorPK;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IPatientPersonDoctorDao;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医患关系实体dao
 *
 * @author wangzehao
 */
@Repository
@Transactional
public class PatientPersonDoctorDaoImpl extends CompatibleBaseDaoImpl<PatientPersonDoctor, PatientPersonDoctorPK> implements IPatientPersonDoctorDao {

    @Override
    public List<PatientPersonDoctor> getByPatientIds(Long doctorId, Set<Long> patientId) {

        if (null == patientId || patientId.isEmpty()) {
            return new ArrayList<>();
        }
        String patientIds = StringUtil.convertListToStr(patientId);
        String hql = "FROM PatientPersonDoctor PPD WHERE PPD.personPK.doctorId=? AND PPD.personPK.patientId IN (" + patientIds + ")";
        List<PatientPersonDoctor> list = super.find(hql, doctorId);
        return list;
    }

    @Override
    public List<PatientPersonDoctor> getByUcPatientIds(Long doctorId, Set<Long> ucPatientId) {
        if (null == ucPatientId || ucPatientId.isEmpty()) {
            return new ArrayList<>();
        }
        String ucPatientIds = StringUtil.convertListToStr(ucPatientId);
        String hql = "FROM PatientPersonDoctor PPD WHERE PPD.personPK.doctorId=? AND PPD.ucPatientId IN (" + ucPatientIds + ")";
        List<PatientPersonDoctor> list = super.find(hql, doctorId);
        return list;
    }

    @Override
    public List<Long> getPatientIdsByDoctorId(Long doctorId) {
        String hql = "select personPK.patientId from PatientPersonDoctor where relationFlag = 0 and personPK.doctorId=?";
        return super.findForAny(hql, doctorId);
    }

    @Override
    public Page<PatientPersonDoctor> getByPeriods(Long doctorId, Date startTime, PageParamVO pageParamVO) {
        String hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId=? and createAt >= ? order by createAt desc";
        return super.pagedQuery(hql, pageParamVO.getPage(), pageParamVO.getNum(), doctorId, startTime);
    }

    @Override
    public List<PatientPersonDoctor> getAllByPeriods(Long doctorId, Date startTime) {
        String hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId=? and createAt >= ? order by createAt desc";
        return super.find(hql, doctorId, startTime);
    }

    @Override
    public List<Long> getDoctorIdsByPatientId(Long patientId) {
        String hql = "select personPK.doctorId from PatientPersonDoctor where personPK.patientId=?";
        return super.findForAny(hql, patientId);
    }

    /**
     * 获取医生患者总数
     *
     * @param doctorId
     *
     * @return
     */
    @Override
    public Long getTotalPatientCount(Long doctorId) {
        return this.getCount("from PatientPersonDoctor where relationFlag = 0 and personPK.doctorId = ? ", doctorId);
    }

    /**
     * 初始化医生今日患者数
     *
     * @param doctorId
     * @param date
     *
     * @return
     */
    @Override
    public Long getTodayPatientCount(Long doctorId, Date date) {
        return this.getCount("from PatientPersonDoctor where relationFlag = 0 and personPK.doctorId = ? and createAt  > ? ", doctorId, date);
    }

    @Override
    public int updateRelationFlag(Long docotrId, List<Long> patientIds) {
        Assert.notNull(docotrId, "医生ID不能为null");
        if (CollectionUtils.isEmpty(patientIds)) {
            return 0;
        }
        Map<String, Object> paramMap = new HashMap<>(3);
        paramMap.put("docotrId", docotrId);
        paramMap.put("operateDate", new Date());
        paramMap.put("patientIds", new HashSet<>(patientIds));

        String sql = "update patient_personal_doctor ppd set ppd.relation_flag = 0,operate_date=:operateDate where doctor_id = :docotrId and " +
                "patient_id in (:patientIds)";
        return super.executeSQLResult(sql, paramMap);
    }

    @Override
    public List<Long> getPatientIds(Long doctorId, Integer relationFlag) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("personPK.doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("relationFlag", relationFlag));
        List<PatientPersonDoctor> patientPersonDoctors = super.findByCriteria(detachedCriteria);
        return patientPersonDoctors.stream()
                                   .map(PatientPersonDoctor::getPersonPK)
                                   .map(PatientPersonDoctorPK::getPatientId)
                                   .collect(Collectors.toList());
    }

    @Override
    public List<PatientPersonDoctor> getPatientPersonDoctorByRelationFlag(Long doctorId, Integer relationFlag) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("personPK.doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("relationFlag", relationFlag));
        return super.findByCriteria(detachedCriteria);
    }

    @Override
    public List<PatientPersonDoctor> getPatientPersonDoctorByUserCenter(Long ucDoctorId, Long ucPatientId){
        String hql = "from PatientPersonDoctor where uc_doctor_id=? and uc_patient_id=?";
        return super.find(hql, ucDoctorId, ucPatientId);
    }

    @Override
    public List<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndRegisterTime(Long doctorId, Date startDate, Date endDate) {
        String hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId = ? and createAt between ? and ? order by createAt desc";
        return super.find(hql, doctorId, startDate, endDate);
    }

    @Override
    public Long countByTime(Long doctorId, Date startTime, Date endTime) {
        return this.getCount("from PatientPersonDoctor where relationFlag = 0 and personPK.doctorId = ? and createAt between ? and ?", doctorId, startTime, endTime);
    }

    @Override
    public List<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndArchive(Long doctorId, List<Long> patientIdList, Integer isArchive) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("personPK.doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("relationFlag", YesNoEnum.NO.getValue()));
        if (CollUtil.isNotEmpty(patientIdList)) {
            if (YesNoEnum.isYes(isArchive)) {
                detachedCriteria.add(Restrictions.in("personPK.patientId", patientIdList));
            } else {
                detachedCriteria.add(Restrictions.not(Restrictions.in("personPK.patientId", patientIdList)));
            }
        }
        return super.findByCriteria(detachedCriteria);
    }

    @Override
    public List<Long> getPatientIdListByPatientIdList(Long doctorId, List<Long> patientIdOnlineChineseList) {
        if(CollUtil.isNotEmpty(patientIdOnlineChineseList)){
            DetachedCriteria detachedCriteria = super.createDetachedCriteria();
            detachedCriteria.add(Restrictions.eq("personPK.doctorId", doctorId))
                    .add(Restrictions.eq("relationFlag", YesNoEnum.NO.getValue()))
                    .add(Restrictions.in("personPK.patientId", patientIdOnlineChineseList));
            List<PatientPersonDoctor> patientPersonDoctorList = super.findByCriteria(detachedCriteria);
            return patientPersonDoctorList.stream()
                    .map(PatientPersonDoctor::getPersonPK)
                    .map(PatientPersonDoctorPK::getPatientId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public Page<PatientPersonDoctor> findPatientPageListByDoctorId(Long doctorId, List<Long> patientIdList, PageParamVO pageParamVO) {
        String hql;
        int pageNo = pageParamVO.getPage();
        int pageSize = pageParamVO.getNum();
        Page<PatientPersonDoctor> patientPersonDoctorPage;
        if (CollUtil.isNotEmpty(patientIdList)) {
            String patientIdListString = patientIdList.stream().map(Object::toString).collect(Collectors.joining(StrPool.COMMA));
            hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId=? and personPK.patientId not in ( " + patientIdListString + ") order by createAt desc";
        } else {
            hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId=? order by createAt desc";
        }
        patientPersonDoctorPage = super.pagedQuery(hql, pageNo, pageSize, doctorId);
        if ((pageNo - 1) * pageSize >= (int) patientPersonDoctorPage.getTotalCount()) {
            patientPersonDoctorPage.setResult(new ArrayList<>());
        }
        return patientPersonDoctorPage;
    }

    @Override
    public List<PatientPersonDoctor> findPatientListByDoctorId(Long doctorId, List<Long> patientIdList) {
        String hql;
        List<PatientPersonDoctor> patientPersonDoctorList;
        if (CollUtil.isNotEmpty(patientIdList)) {
            String patientIdListString = patientIdList.stream().map(Object::toString).collect(Collectors.joining(StrPool.COMMA));
            hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId=? and personPK.patientId not in ( " + patientIdListString + ") order by createAt desc";
        } else {
            hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId=? order by createAt desc";
        }
        patientPersonDoctorList = super.find(hql, doctorId);
        return patientPersonDoctorList;
    }

    @Override
    public Page<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndRegisterTimeV2(Integer pageNo, Integer pageSize, Long doctorId, Date startDate, Date endDate, List<Long> ucPatientIds, Long projectId) {
        String hql = "from PatientPersonDoctor where relationFlag = 0 and  personPK.doctorId = ? and createAt between ? and ? ";
        if (Objects.nonNull(projectId) && projectId != -1) {
            String patientIdListString = ucPatientIds.stream().map(Object::toString).collect(Collectors.joining(StrPool.COMMA));
            hql = hql + " and ucPatientId in (" + patientIdListString + ") ";
        } else if (Objects.nonNull(projectId)) {
            String patientIdListString = ucPatientIds.stream().map(Object::toString).collect(Collectors.joining(StrPool.COMMA));
            hql = hql + " and ucPatientId not in (" + patientIdListString + ") ";
        }
        hql = hql + " order by createAt desc";
        Page<PatientPersonDoctor> patientPersonDoctorPage = super.pagedQuery(hql, pageNo, pageSize, doctorId, startDate, endDate);
        if ((pageNo - 1) * pageSize >= (int) patientPersonDoctorPage.getTotalCount()) {
            patientPersonDoctorPage.setResult(new ArrayList<>());
        }
        return patientPersonDoctorPage;
    }
}
