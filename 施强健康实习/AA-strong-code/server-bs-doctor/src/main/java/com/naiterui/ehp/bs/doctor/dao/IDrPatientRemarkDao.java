/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * @Description 患者备注信息DAO接口

 * @since 1.5
 */
public interface IDrPatientRemarkDao extends IEntityDao<DrPatientRemarkname, Long> {

    /**
     * 根据医生ID、患者ID修改备注名 IDrPatientRemarknameDao.updateRemarknameByHql()

     * @Date 2015年12月2日
     * @since 1.5
     * @param doctorId
     *        医生ID
     * @param patientId
     *        患者ID
     * @param remarkName
     *        患者备注名
     * @return 成功更新记录数
     */
    @Deprecated
    int updateRemarknameByHql(Long doctorId, Long patientId, String remarkName);

    /**
     * 获取医生针对患者备注名
     * IDrPatientRemarknameDao.getRemarkname()

     * @Date 2016年4月26日
     * @since 2.3.0
     * @param doctorId
     * @param patientId
     * @return
     */
    DrPatientRemarkname getRemarkname(Long doctorId, Long patientId);


    /**
     *
     *  获取备注信息
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @param patientProfileId  就诊人ID
     * @return {@link DrPatientRemarkname }
     */
    DrPatientRemarkname getRemarkInfoAndPatientProfileId(Long doctorId, Long patientId, Long patientProfileId);

    /**
     * 根据医生ID和患者id查找相应的备注名列表
     * @Description
     * @param doctorId
     * @param patientIds
     * @return
     * @History 2017年6月13日 by wangchuan
     */
    List<DrPatientRemarkname> getRemarkInfoList(Long doctorId, List<Long> patientIds);

    void remove(Long doctorId, Long patientId);

    /**
     * 根据用户中心id查找相应的备注名列表
     *
     * @param ucDoctorId
     * @param ucPatientIds
     * @return {@link List< DrPatientRemarkname>}
     * @author lx
     * @date 2021/12/30 19:51
     */
    List<DrPatientRemarkname> getRemarkInfoListByUcIds(Long ucDoctorId, List<Long> ucPatientIds);

    /**
     *  根据就诊人ID获得医生对患者备注
     *
     * @param patientProfileId
     * @return {@link DrPatientRemarkname }
     */
    DrPatientRemarkname getRemarkInfoByPatientProfileId(Long doctorId, Long patientId, Long patientProfileId);
}
