package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.domain.PatientPersonDoctorPK;

import java.util.List;

/**
 * Created by 王泽浩 on 16/8/1.
 */
public interface IPatientPersonDoctorDao extends IEntityDao<PatientPersonDoctor, PatientPersonDoctorPK> {

    /**
     * 或者医生绑定的所有患者
     * @param doctorId
     * @return
     */
    List<PatientPersonDoctor> getDoctorBindPatients(Long doctorId, Integer relationFlag);

    /**
     * 获取患者绑定的私人医生
     * IPatientPersonDoctorDao.getPatientFirstBindDoctor()
     * @Author xuchong
     * @Date 2016年8月2日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    List<PatientPersonDoctor> getPersonPatientBindDoctor(Long patientId);

    /**
     *
     * @Title: getPatientDoctorRelation
     * @author: chengqiang
     * @Description: 根据患者id,医生id获取医患关系
     * @date: 2018年8月9日 下午6:59:08
     * @param patientId 患者id
     * @param doctorId 医生id
     * @return
     * @return: List<PatientPersonDoctor>
     */
    List<PatientPersonDoctor> getPatientDoctorRelation(Long doctorId,Long patientId,Integer relationFlag);

    /**
     * 根据医生患者信息查询医患关系
     *
     * @param patientId
     * @param doctorId
     *
     * @return
     */
    List<PatientPersonDoctor> getPatientDoctorRelation(Long patientId, Long doctorId);


    List<PatientPersonDoctor> getPatientDoctorRelationByUserCenter(List<Long> patientId, Long doctorId);


    /**
     * 医患关系
     * @param ucDoctorId
     * @param ucPatientId
     * @param relationFlag
     * @return
     */
    List<PatientPersonDoctor> patientDoctorRelation(Long ucDoctorId,Long ucPatientId, Integer relationFlag);

    /**
     * 患者是否绑定过医生
     * 参数不能使用患者id，一个患者会有桐庐和海南两个patientId的情况
     *
     * @param ucPatientId 患者用户中心id
     * @return
     */
    boolean existPatientDoctorRelation(Long ucPatientId);

    /**
     * 患者是否绑定过医生
     * 参数不能使用患者id，一个患者会有桐庐和海南两个patientId的情况
     *
     * @param ucPatientId 患者用户中心id
     * @return
     */
    boolean existPatientDoctorRelation(Long ucPatientId, Long ucDoctorId);

    PatientPersonDoctor getLatestDoctor(Long ucPatientId, Integer relationFlag);

    PatientPersonDoctor getLatestDoctor(Long ucPatientId, Integer relationFlag, List<Integer> sourceList);


    /**
     * 患者关注的医生用户中心id集合
     * @param ucPatientId
     * @return
     */
    List<Long> getPatientBindDoctorUcUserId(Long ucPatientId);
}
