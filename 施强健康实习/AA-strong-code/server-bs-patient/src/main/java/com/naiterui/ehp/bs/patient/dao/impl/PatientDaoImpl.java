package com.naiterui.ehp.bs.patient.dao.impl;

import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

import com.naiterui.ehp.bs.patient.service.IPatientMybatisService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;

import javax.annotation.Resource;

/**
 * 患者基础信息持久化实现
 * @Description 数据库操作
 * @see DefaultBaseDaoImpl、IPatientDao

 * @version 2015年6月18日 下午5:04:58 by Amber
 */
@Repository
public class PatientDaoImpl extends DefaultBaseDaoImpl<Patient,Long> implements IPatientDao {
    @Resource
    private IPatientMybatisService patientMybatisService;

    @Override
    // TODO Encrypt
    public Patient getPatientByOpenId(String openId) {
//        String sql = "from Patient p where p.openId = ?";
//		List<Patient> patients;
//		patients = super.find(sql, openId);
//		return patients.size() > 0 ? patients.get(0) : null;
        return patientMybatisService.getPatientByOpenId(openId);
    }

    @Override
    public boolean existAttendRelation(Long patientId, Long doctorId) {
        String sql = "select * from attend where patient_id = ? and doctor_id = ? ";
        List<Object[]> attends = super.findBySQLQuery(sql, patientId, doctorId);
        return attends.size() > 0;
    }

    @Override
    public boolean existPersonalRelation(Long patientId, Long doctorId) {
        return this.findPersonalRelation(patientId, doctorId);
    }

    private boolean findPersonalRelation(Long patientId, Long doctorId) {
        String sql = "select * from patient_personal_doctor where patient_id = ? and doctor_id = ? ";
        List<Object[]> attends;
        attends = this.findBySQLQuery(sql, patientId, doctorId);
        return attends.size() > 0;
    }

    @Override
    public void cancelAttend(Long patientId, Long doctorId) {
        String sql = "delete from attend where patient_id = ? and doctor_id = ? ";
        super.executeSQL(sql, patientId, doctorId);
    }

    @Override
    // todo Encrypt
    public Patient getPatientByUnionId(String unionId) {
//        String hql = "from Patient p where p.unionId = ?";
//        List<Patient> patients = super.find(hql, unionId);
//        return patients.size() > 0 ? patients.get(0) : null;
        return patientMybatisService.getPatientByUnionId(unionId);
    }

    @Override
    // 无用
    public Patient getPatientByUnionIdAndOpenId(String unionId, String openId){
        String hql = "from Patient p where p.unionId = ? and p.openId = ?";
        List<Patient> patients = super.find(hql, unionId, openId);
        return patients.size() > 0 ? patients.get(0) : null;
    }

    @Override
    public List<BigInteger> getPersonalIds(Long patientId, boolean isDisable) {
        String sql = "select r.doctor_id from patient_personal_doctor r,doctor d where r.patient_id = ? and r.doctor_id = d.id ";
        // 不含禁用状态医生，只取启用状态医生。否则不过滤改状态
        if (!isDisable) {
            sql += " and d.account_status = 0";
        }
        return (List) super.findBySQLQuery(sql, patientId);
    }

    @Override
    public List<BigInteger> getPersonalIds(Long patientId) {
        // 取所有非禁用状态私人医生
        return this.getPersonalIds(patientId, false);
    }

    @Override
    // todo Encrypt
    public Patient getByPhone(String phoneNum) {
//        String hql = "from Patient where phone = ?";
//        List<Patient> result = super.find(hql, phoneNum);
//        return result.size() > 0 ? result.get(0) : null;
        return patientMybatisService.getByPhone(phoneNum);
    }

    @Override
    // todo Encrypt
    public Patient getByPhone(String phoneNum, Integer agencyId) {
//        String hql = "from Patient where phone = ? and agencyId = ?";
//        List<Patient> result = super.find(hql, phoneNum, agencyId);
//        return result.size() > 0 ? result.get(0) : null;
        return patientMybatisService.getByPhone(phoneNum, agencyId);
    }

    @Override
    public void addPersonalDoctor(Long doctorId, Long patientId, int source) {
        String sql = "insert into patient_personal_doctor (doctor_id,patient_id,source) values (?,?,?)";
        super.executeSQL(sql, doctorId, patientId, source);
    }

    @Override
    public void addPersonalDoctorByUserCenter(Long doctorId, Long patientId, int source, Integer authorizeStatus, Long ucPatientId, Long ucDoctorId){
        String sql = "insert into patient_personal_doctor (doctor_id,patient_id,source,authorize_status, uc_patient_id, uc_doctor_id) values (?,?,?,?,?,?)";
        super.executeSQL(sql, doctorId, patientId, source, authorizeStatus, ucPatientId, ucDoctorId);
    }


    @Override
    public void addPersonalDoctorByUserCenter(Long doctorId, Long patientId, int source, Integer authorizeStatus, Long ucPatientId, Long ucDoctorId, Integer bindType){
        String sql = "insert into patient_personal_doctor (doctor_id,patient_id,source,authorize_status, uc_patient_id, uc_doctor_id, bind_type) values (?,?,?,?,?,?,?)";
        super.executeSQL(sql, doctorId, patientId, source, authorizeStatus, ucPatientId, ucDoctorId, bindType);
    }


    @Override
    public void attendDoctor(Long doctorId, Long patientId) {
        String sql = "insert into attend (doctor_id,patient_id) values (?,?)";
        super.executeSQL(sql, doctorId, patientId);
    }

    @Override
    public void update(Patient patient) {
        patient.setChangedAt(new Date());
        patientMybatisService.updateById(patient);
    }

    @Override
    public void saveOrUpdatePatient(Patient patient) {
        patient.setChangedAt(new Date());
        patientMybatisService.saveOrUpdate(patient);
    }

    @Override
    public Patient getPatient(Long patientId) {
        return super.get(patientId);
    }

    @Override
    public void updateCancelStatus(String unionId, int cancelStatus) {
        String sql = "update patient set cancel = ? where union_id = ?";
        this.executeSQL(sql, cancelStatus, unionId);

    }

    /**
     * 根据手机号获取患者记录
     * @Author fangguanhong
     * @Date 2016-4-11
     * @since 1.0.0
     * @param phone
     * @return
     * @see com.naiterui.ehp.bs.patient.dao.IPatientDao#getPatientByPhone(java.lang.String)
     */
    @Override
    // 无用
    public Patient getPatientByPhone(String phone) {
        String hql = " from Patient where phone=?";
        List<Patient> ptList = super.find(hql, phone);
        if (null != ptList && ptList.size() > 0) {
            return ptList.get(0);
        }
        return null;
    }

    @Override
    // 无用
    public Map<Long, Patient> getPatientMap(Set<Long> patientIdSet) {

        Map<Long, Patient> resultMap = new HashMap<>();
        String patiendIdStr = StringUtil.convertCollection(patientIdSet);
        if (StringUtils.isBlank(patiendIdStr)) {
            return resultMap;
        }
        String hql = "FROM Patient WHERE id IN (" + patiendIdStr + ")";
        List<Patient> patientList = super.find(hql, new Object[] {});
        if (CollectionUtils.isNotEmpty(patientList)) {
            for (Patient patient : patientList) {
                resultMap.put(patient.getId(), patient);
            }
        }
        return resultMap;
    }

    @Override
    // 无用
    public void updateIdNo(Long patientId, String idNo) {
        Patient patient = this.get(patientId);
        patient.setIdCard(idNo);
        this.update(patient);
    }

    @Override
    public Map<Long, Boolean> existPersonalByDoctorIds(Long ucPatientId, List<Long> ucDoctorIds) {
        Map<Long, Boolean> map = new HashMap<>();
        for (Long ucDoctorId : ucDoctorIds) {
            map.put(ucDoctorId, false);
        }
        String queryStr = StringUtil.convertCollection(ucDoctorIds);
        // 如果查询一个字段的话，那所有的的值会放到第一个object数组中，不会创建多个数组
        String sql = "select uc_doctor_id, uc_patient_id from patient_personal_doctor where uc_patient_id = ? and uc_doctor_id in(" + queryStr + ") and relation_flag = 0";
        List<Object[]> attends = super.findBySQLQuery(sql, ucPatientId);
        if (attends != null && !attends.isEmpty()) {
            for (Object[] column : attends) {
                Long ucDoctorId = ((BigInteger) column[0]).longValue();
                map.put(ucDoctorId, true);
            }
        }
        return map;
    }

    @Override
    // todo Encrypt
    public Patient getPatientByUcUserId(Long ucUserId){
//        String hql = " from Patient where uc_user_id=?";
//        List<Patient> ptList = super.find(hql, ucUserId);
//        if (null != ptList && ptList.size() > 0) {
//            return ptList.get(0);
//        }
//        return null;
        return patientMybatisService.getPatientByUcUserId(ucUserId);
    }

    @Override
    // todo Encrypt
    public Patient getPatientByUcUserIdAndAgencyId(Long ucUserId, Integer code) {
//        String hql = " from Patient where ucUserId=? and agencyId = ?";
//        List<Patient> ptList = super.find(hql, ucUserId, code);
//        if (CollectionUtils.isNotEmpty(ptList)) {
//            return ptList.stream().sorted(Comparator.comparing(Patient::getCreateAt).reversed()).collect(Collectors.toList()).get(0);
//        }
//        return null;
        return patientMybatisService.getPatientByUcUserIdAndAgencyId(ucUserId, code);
    }

    @Override
    public String getHaiNanHeadUrlByUcUserId(Long ucUserId) {
        String hql = "select head_url from patient where uc_user_id = ? and agency_id = 1";
        List<Object> bySQLQuery = super.findBySQLQuery(hql, ucUserId);
        if (CollectionUtils.isNotEmpty(bySQLQuery)){
            return (String) bySQLQuery.get(0);
        }
        return null;
    }

    @Override
    public String getTongLuHeadUrlByUcUserId(Long ucUserId) {
        String hql = "select head_url from patient where uc_user_id = ? and agency_id = 2";
        List<Object> bySQLQuery = super.findBySQLQuery(hql, ucUserId);
        if (CollectionUtils.isNotEmpty(bySQLQuery)){
            return (String) bySQLQuery.get(0);
        }
        return null;
    }

    @Override
    public Integer getSubscribe(Long ucUserId) {
        String sql = "from patient where uc_user_id = ? and cancel = 1 ";
        Long count = super.getSqlCount(sql, ucUserId);
        return count.intValue();
    }
}
