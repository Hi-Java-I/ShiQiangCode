package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IMedicationRecomInfoDao extends IEntityDao<DrMedicationRecomInfo, Long> {

    /**
     * 根据推荐ID查询推荐处方信息
     *
     * @param recommendId 推荐ID
     *
     * @return
     *
     * @Description
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    DrMedicationRecomInfo getRecomInfoByRecomId(Long recommendId);

    /**
     * 根据推荐ID查询推荐处方信息(写库)
     * IMedicationRecomInfoDao.getRecomInfoByRecomIdWrite()
     *
     * @param recommendId
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    DrMedicationRecomInfo getRecomInfoByRecomIdWrite(Long recommendId);

    /**
     * 根据推荐ID集合获取推荐处方信息
     * IMedicationRecomInfoDao.getRecomInfoByRecomIds()
     *
     * @param recommendIdSet
     *
     * @return
     *
     * @Date 2017年12月20日
     * @since 2.14
     */
    List<DrMedicationRecomInfo> getRecomInfoByRecomIds(Set<Long> recommendIdSet);

    /**
     * @param recomIds
     *
     * @return
     */
    Map<Long, DrMedicationRecomInfo> getRecomInfoMap(Set<Long> recomIds);

    /**
     * 更新处方信息中的审核药师
     *
     * @param recomId
     */
    void updateRecomInfoPharmacist(Long recomId, String pharmacistName);

    /**
     * 更新医生签名时间
     *
     * @param recomId
     * @param status
     * @param signTime
     */
    void updateDoctorSignStatus(Long recomId, Integer status, Date signTime);


    /**
     * 批量更新医生签名时间、状态
     *
     * @param recomIds
     * @param status
     * @param signTime
     */
    void batchUpdateDoctorSignStatus(List<Long> recomIds, Integer status, Date signTime);

    /**
     * 更新药师签名时间
     *
     * @param recomId
     * @param status
     * @param signTime
     */
    void updatePharmacistSignStatus(Long recomId, Integer status, Date signTime);

    Long countByDoctorIdAndCheckingStatusIn(Long doctorId, List<Integer> checkingStatus);

    Long countByDoctorIdAndCheckingStatus(Long doctorId, Integer checkingStatus);


    /**
     * 修改处方信息患者id
     *
     * @param recomIds
     * @param patientId
     * @param ucPatientId
     * @param patientName
     * @param patientAge
     * @param patientGender
     */
    void updatePatientIdByRecomIds(List<Long> recomIds, Long patientId, Long ucPatientId, String patientName, Integer patientAge, Integer patientGender);

}
