package com.naiterui.ehp.bs.doctor.dao;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.ehp.bp.domain.DrMessageConsultCharge;
import com.naiterui.ehp.bs.doctor.vo.PatientMessageChargeVO;
import com.naiterui.ehp.bs.doctor.vo.RevisitFlagVO;

public interface IDrMessageConsultChargeDao {

    /**
     * 根据医生id与患者id查询诊金
     * DrMessageConsultChargeDaoImpl.getChargeById()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年3月31日
     * @since 2.7.0
     */
    Integer getChargeById(Long doctorId, Long patientId);

    /**
     * 根据医生id和患者列表获取收费金额列表
     * DrMessageConsultChargeDaoImpl.getChargeListByDoctorId()
     *
     * @param doctorId
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年3月31日
     * @since 2.7.0
     */
    Map<Long, Integer> getChargeListByDoctorId(Long doctorId);

    /**
     * 批量保存医生对患者的收费设置
     * DrMessageConsultChargeDaoImpl.saveChargeByDoctorId()
     *
     * @param doctorId
     * @param changeVOList
     *
     * @Author guoyongxiang
     * @Date 2017年3月31日
     * @since 2.7.0
     */
    void saveChargeByDoctorId(Long doctorId, Set<PatientMessageChargeVO> changeVOList);

    /**
     * 根据医生ID删除收费设置
     * IDrMessageConsultChargeDao.deleteChareByDoctorId()
     *
     * @param doctorId
     *
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     */
    void deleteChareByDoctorId(Long doctorId);

    /**
     * 根据医生ID删除指定患者的收费设置
     * IDrMessageConsultChargeDao.deleteChareByDoctorId()
     *
     * @param doctorId
     * @param patientIds
     *
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     */
    void deleteChareByDoctorId(Long doctorId, Set<Long> patientIds);


    /**
     * 根据患者id及医生id查询该患者对应医生的诊金
     *
     * @param doctorIds 医生id
     * @param patientId 患者id
     *
     * @return
     */
    Map<Long, Integer> getChargeListByPatientId(List<Long> doctorIds, Long patientId);

    /**
     * 获取医生诊费信息
     *
     * @param doctorIds 医生 id (老的 id,注意不是用户中心 id)
     * @param patientId 患者 id (注意是用户中心 id)
     * @return 医生诊费信息
     * @author liuqiuyi
     * @date 2022/3/29 11:13
     */
    List<DrMessageConsultCharge> getChargeByPatientIds(Set<Long> doctorIds, Long patientId);

    List<RevisitFlagVO> findRevisitFlag(Date dateGte, Date dateLt);
}