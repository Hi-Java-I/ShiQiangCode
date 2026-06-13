package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.vo.doctor.DoctorDiagnosisInfoVO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.common.vo.recom.ImportChinesePrescriptionInfoVO;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dto.prescription.RecomDetailDTO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 线上处方表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface IDrMedicationRecomService extends IService<MedicationRecom> {

    /**
     * 查下线上处方基本信息
     * 只需要返回serialNumber字段 和 用药周期字段
     *
     * @param presId
     * @return
     */
    PresActivityInfoBO getOnlinePresInfo(Long presId);

    /**
     * 查询线上处方基本信息
     *
     * @param serialNumber
     * @return
     */
    MedicationRecom getOnlinePresInfoBySerialNumber(String serialNumber);

    List<MedicationRecom> getOnlinePresInfoBySerialNumberList(Set<String> serialNumberList);

    MedicationRecom getMedicationRecomInfo(Long recomId);


    @Deprecated
    List<MedicationRecom> getMedicationRecomInfos(List<Long> recomIds);


    /**
     * 根据医患用户中心id，获取最近的一次处方信息
     *
     * @param ucDoctorId   医生用户中心id
     * @param ucPatientId  患者用户中心id
     * @return {@link MedicationRecom}
     */
    MedicationRecom getLastMedicationRecomByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId);

    /**
     * 根据医患id，获取最近的一次处方信息
     *
     * @param doctorId   医生id
     * @param patientId  患者id
     * @return {@link MedicationRecom}
     */
    MedicationRecom getLastMedicationRecomByDoctorPatientId(Long doctorId, Long patientId);

    List<MedicationRecom> batchGetPassedMedicationRecomByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds);


    /**
     * 获取线上处方临观获取标志信息
     *  key:处方id  value:临观标记描述
     *
     * @param recomIds recom id
     * @return {@link Map}<{@link Long}, {@link String}>
     */
    Map<Long, String> getRecomActivityInfoMapByRecomIds(@Param("ids") List<Long> recomIds);

    /**
     * 根据医生id获取建档的线上患者id
     *
     * @param doctorId 医生老id
     * @return
     */
    List<Long> getOnlinePatientIdArchiveListByDoctorId(Long doctorId);

    /**
     * 根据医患id，获取最近的一次审核通过的处方信息
     *
     * @param doctorId   医生id
     * @param patientId  患者id
     * @return {@link MedicationRecom}
     */
    MedicationRecom getLastPassedMedicationRecomByDoctorPatientId(Long doctorId, Long patientId);

    /**
     * 获取线下处方信息
     * @param presId
     * @return
     */
    PresActivityInfoBO getOfflinePresInfo(Long presId);

    List<MedicationRecom> getOnlinePresInfoByTypeAndIdList(Integer recomType, List<Long> recomIdList);

    /**
     * 根据医患用户中心id，获取最近的一次审核通过的处方信息
     *
     * @param ucDoctorId   医生id
     * @param ucPatientId  患者id
     * @return {@link MedicationRecom}
     */
    MedicationRecom getLastPassedMedicationRecomByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId);

    /**
     * 根据医患用户中心id和问诊id获取处方
     *
     * @param ucDoctorId   医生id
     * @param ucPatientId  患者id
     * @return {@link MedicationRecom}
     */
    List<MedicationRecom> getByCureConsult(Long ucDoctorId, Long ucPatientId, Long cureConsultId);

    MedicationRecom getLastPassedMedicationRecomByUcDoctorPatientIdBusinessTime(Long ucDoctorId, Long ucPatientId, Date businessTime);

    /**
     * 根据处方笺编号批量查询
     *
     * @param serialNumbers
     * @return
     */
    List<MedicationRecom> getBySerialNumbers(Set<String> serialNumbers);


    /**
     * 导入中药处方实例信息
     *
     * @param serialNumber
     * @return
     */
    ImportChinesePrescriptionInfoVO getHistoryPrescriptionInfo(String serialNumber);

    @Transactional(rollbackFor = Exception.class)
    List<MedicationRecom> queryOtherSonInstanceBySn(String instanceSn);

    /**
     * 批量查询医生最新开方时间
     * @param doctorIds
     * @return
     */
    Map<Long, Date> doctorLastPrescriptionTime(List<Long> doctorIds);

    /**
     * 批量查询医生协定方数量
     *
     * @param doctorIds
     * @return
     */
    Map<Long, Integer> doctorProtocolPrescriptionNum(List<Long> doctorIds);

    List<MedicationRecom> getByDateListAndUcPatientId(Long ucPatientId, Long ucDoctorId, List<String> dateList);

    Integer getRecomStatus(Long recomId);

    List<Long> filterInvalidRecommend(List<Long> recomIds);

    RecomDetailDTO getRecomDetailsByInstanceSn(Set<String> instanceSnList);

    Map<String, String> activityInfoWithRecom(QueryRecommendDetailRequest queryRecommendDetailRequest);

    List<MedicationRecommendDTO> selectConsultSetCancelCure(LocalDateTime createTime);

    MedicationRecommendDTO selectMedicationRecommendRecently(Long ucPatientId, Long ucDoctorId);

    List<MedicationRecomDrugCycleVO> getMedicationDrugCycleBySerialNumbers(List<String> serialNumbers);

    void updatePatientIdBySerialNumbers(List<String> serialNumbers, Long patientId, Long ucPatientId, Long consultId, Long patientProfileId);

    MedicationRecom getBySerialNumber(String serialNumber);

    List<DoctorDiagnosisInfoVO> getHistoryDiagnosisRecord(Long doctorId, Integer medicationType, String queryTime);

    MedicationRecom getLastRecomIdByUcPatientId(Long ucPatientId);
}