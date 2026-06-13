/**
 *
 */
package com.naiterui.ehp.bs.doctor.service;

import java.util.List;
import java.util.Map;

import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bs.doctor.vo.PatientRemarkNameVO;

/**

 * @Description 患者备注信息Service
 * @since v1.5
 */
public interface IDrPatientRemarkService {


    /**
     * 获取备注信息
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     *
     * @return
     *
     * @Description
     * @History 2017年6月13日 by wangchuan
     */
    DrPatientRemarkname getRemarkInfo(Long doctorId, Long patientId);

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
     * 更新或保存备注信息
     *
     * @param remarkInfo
     *
     * @Description
     * @History 2017年6月13日 by wangchuan
     */
    void saveOrUpdateRemarkInfo(DrPatientRemarkname remarkInfo);

    /**
     * 将患者备注信息放到map中
     *
     * @param doctorId
     *
     * @return
     *
     * @Description key-value: 患者ID-备注信息
     */
    Map<Long, DrPatientRemarkname> getRemarkInfo2Map(Long doctorId);

    /**
     * 将患者备注信息放到map中
     *
     * @param doctorId
     * @param patientIds
     *
     * @return
     *
     * @Description key-value: 患者ID-备注信息
     * @History 2017年6月20日 by wangchuan
     * @since V2.8.0
     */
    Map<Long, DrPatientRemarkname> getRemarkInfo2Map(Long doctorId, List<Long> patientIds);

    /**
     * 删除医患关系备注名
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     */
    void deleteDrPatientRemark(Long doctorId, Long patientId);

    /**
     * 根据用户中心id获取医生的患者的备注名
     *
     * @param ucDoctorId
     * @param ucPatientIds
     * @return {@link CommonResponse< List< PatientRemarkNameVO>>}
     * @author lx
     * @date 2021/12/30 19:49
     */
    CommonResponse<List<PatientRemarkNameVO>> getDoctorPatientRemarkInfo(Long ucDoctorId, List<Long> ucPatientIds);

    /**
     *  根据就诊人ID获得医生对患者备注
     *
     * @param patientProfileId
     * @return {@link DrPatientRemarkname }
     */
    DrPatientRemarkname getRemarkInfoByPatientProfileId(Long doctorId, Long patientId, Long patientProfileId);
}
