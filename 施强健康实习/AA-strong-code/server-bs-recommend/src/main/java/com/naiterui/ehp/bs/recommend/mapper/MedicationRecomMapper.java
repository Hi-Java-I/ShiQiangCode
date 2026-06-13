package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescriptionDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrCommonPrescriptionDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bo.RecomSignExceptionBO;
import com.naiterui.ehp.bs.recommend.dto.MallPrescriptionBaseInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.ApplicationRecordVO;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OnlinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.SimpleRecomDiagnosisVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/8/2
 * @Description:
 */
@Mapper
public interface MedicationRecomMapper extends BaseMapper<MedicationRecom> {

    MedicationRecom getLastMedicationRecomId(@Param("recomType") Integer recomType,
                               @Param("doctorId") Long doctorId, @Param("patientId") Long patientId);

    MedicationRecom getLastMedicationRecomIdPatientMerge(@Param("recomType") Integer recomType,
                                                         @Param("doctorId") Long doctorId, @Param("ucPatientId") Long ucPatientId, @Param("patientProfileId") Long patientProfileId);

    /**
     * 根据医生id和患者id，获取最后一次用药推荐
     *
     * @param recomType 处方类型
     * @param ucPatientId 用户中心患者id
     * @param ucDoctorId 用户中心医生id
     * @param statusList
     * @return 用药推荐信息
     * @author liuqiuyi
     * @date 2022/6/17 11:23
     */
    MedicationRecom getLastMedicationByUcDoctorIdAndUcPatientId(@Param("recomType") Integer recomType,
                                                                @Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId,
                                                                @Param("statusList") List<Integer> statusList,
                                                                @Param("patientProfileId")Long patientProfileId);

    void insertChineseCustomPrescriptionDiagnosisBatch(List<ChineseCustomPrescriptionDiagnosis> list);

    void insertDrCommonPrescriptionDiagnosisBatch(List<DrCommonPrescriptionDiagnosis> list);

    void insertDrMedicationRecomDetailBatch(List<MedicationRecomDetail> list);

    List<MedicationRecomVO> getMedicationRecomByPatient(@Param("patientId")Long patientId, @Param("pageNo")int pageNo, @Param("pageSize")int pageSize,@Param("queryType")int queryType);

    @Deprecated
    List<MedicationRecomVO> getMedicationRecomByPatientUserCenter(@Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO, @Param("pageNo") int pageNo, @Param("pageSize") int pageSize, @Param("queryType") Integer queryType);

    List<Long> getRecomIdsByParam(@Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO, @Param("pageNo") int pageNo, @Param("pageSize") int pageSize);

    List<Long> getRecomIdsByParamList(@Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO);

    List<MedicationRecomVO> getRecomDetailByIds(@Param("recommendIds") List<Long> recommendIds);

    List<MedicationRecomVO> medicationRecomByInstanceSnList(@Param("instanceSnList") Set<String> instanceSnList, @Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO);
    List<ApplicationRecordVO> medicationRecomList(@Param("instanceSnList") Set<String> instanceSnList);
    List<ApplicationRecordVO> listMedicationRecomByInstanceSn(@Param("instanceSn") String instanceSn);

    List<MedicationRecomVO> unitedHealthRecomByInstanceSnList(@Param("instanceSnList") Set<String> instanceSnList, @Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO);

    List<MedicationRecomVO> getMedicationRecomByDoctorAssistant(@Param("ucPatientId")Long ucPatientId, @Param("pageNo")int pageNo, @Param("pageSize")int pageSize,@Param("queryType")int queryType);

    int getMedicationRecomByPatientCount(@Param("patientId")Long patientId, @Param("queryType")int queryType);

    int getMedicationRecomByPatientCountUserCenter(@Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO);

    int getMedicationRecomByPatientCountDoctorAssistant(@Param("ucPatientId")Long ucPatientId, @Param("queryType")int queryType);

    List<MedicationRecomVO> getMedicationRecomByPatientAndStatus(@Param("patientId") Long patientId, @Param("status") int status);

    int getMedicationRecomByPatientAndStatusCount(@Param("patientId") Long patientId, @Param("status") int status);

    IPage<MedicationRecomVO> getNoPayList(Page<MedicationRecomVO> medicationRecomVOPage, Long patient);

    IPage<MedicationRecomVO> getMedicationRecomPay(Page<MedicationRecomVO> medicationRecomVOPage,@Param("patientId") Long patientId);

    int getMedicationRecomPayCount(@Param("patientId") Long patientId);

    int getMedicationRecomUnpaidCount(@Param("patientId") Long patientId);

    List<MedicationRecomVO> getMedicationByRecomIds(@Param("recomIds") Set<Long> recomIds);

    /**
     * 根据处方id获取详情【商城使用】
     * @param prescriptionIds
     * @return
     */
    List<MallPrescriptionVO> getMallRecomByRecomIds(@Param("prescriptionIds") Set<Long> prescriptionIds);


    /**
     * 获取有效的处方【商城使用】
     * @param prescriptionIds
     * @return
     */
    List<MallPrescriptionVO> getMallEffectiveRecomByRecomIds(@Param("prescriptionIds") Set<Long> prescriptionIds);

    /**
     * 健康商城统一处理处方状态
     * @param prescriptionIds
     * @param status
     */
    void updatePrescriptionStatus(@Param("prescriptionIds") Set<Long> prescriptionIds, @Param("status") Integer status);

    Integer updateRecomStatusById( MedicationRecom medicationRecom);

    /**
     * 获取医生当月处方数
     * @param doctorId
     * @param startDate
     * @param endDate
     * @return
     */
    Integer selectRecommendCountByDoctorId(@Param("doctorId")Long doctorId, @Param("startDate")String startDate, @Param("endDate")String endDate);

    /**
     * 获取医生给患者开具的最近一个月的处方诊断
     *
     * @param doctorId
     * @param patientId
     * @return {@link List< SimpleRecomDiagnosisVO>}
     * @author lx
     * @date 2021/12/9 15:19
     */
    List<SimpleRecomDiagnosisVO> getRecomDiagnosisByDoctorIdAndPatientId(@Param("doctorId")Long doctorId, @Param("patientId")Long patientId);


    List<SimpleRecomVO> getRecomByUcDoctorIdAndUcPatientIdAndTime(@Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo")LocalDateTime timeTo);

    List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(@Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo")LocalDateTime timeTo);

    /**
     * 线上处方列表
     */
    IPage<OnlinePrescriptionVO> getOnlinePrescriptionPageList(Page<OnlinePrescriptionVO> page,
                                                              @Param("prescriptionDTO") PrescriptionDTO prescriptionDTO,
                                                              @Param("statusList") List<Integer> statusList);

    /**
     * 线上处方列表
     */
    List<OnlinePrescriptionVO> getOnlinePrescriptionList(@Param("recommendIdList") List<Long> recommendIdList);

    /**
     * 获取线上处方诊断信息
     * @param ids
     * @return
     */
    List<DiagnosisRecomVO> getDiagnosisInfo(@Param("ids")List<Long> ids);


    /**
     * 获取线上处方诊断信息
     * @param recomId
     * @param diagnosisType
     * @return
     */
    List<DiagnosisRecomVO> getDiagnosisInfoByType(@Param("recomId") Long recomId, @Param("diagnosisType") Integer diagnosisType);

    /**
     * 获取线下处方诊断信息
     * @param ids
     * @return
     */
    List<DiagnosisRecomVO> getDiagnosisInfoOffline(@Param("ids")List<Long> ids);

    /**
     * 中医处方诊断信息
     * @param recomId
     * @return
     */
    List<DiagnosisRecomVO> getChineseDiagnosisList(Long recomId);

    List<DiagnosisVO> getDiagnosisListByRecomId(Long recomId);

    List<DiagnosisVO> listDiagnosisListByRecomIds(@Param("recomIds") Set<Long> recomIds);


    /**
     * 获取签名异常处方
     * @return
     */
    List<RecomSignExceptionBO> getSignExceptionRecom(@Param("recomId")Long recomId);


    /**
     * 处方基本信息
     * @param ids
     * @return
     */
    List<MallPrescriptionBaseInfoDTO> getMallPrescriptionBaseInfo(@Param("ids")List<Long> ids);

    /**
     * 处方基本信息
     * @param serialNumbers
     * @return
     */
    List<MallPrescriptionBaseInfoDTO> getMallPrescriptionBaseInfoBySn(@Param("serialNumbers")List<String> serialNumbers);


    /**
     * 获取医患上次协定方实例
     *
     * @param doctorId
     * @param ucPatientId
     * @param patientProfileId
     * @return
     */
    MedicationRecom getLastXdfMedicationRecom(@Param("doctorId") Long doctorId, @Param("ucPatientId") Long ucPatientId, @Param("patientProfileId") Long patientProfileId);


    List<Diagnosis> selectDiagnosisByRecommendIdList(@Param("recommendList") List<Long> recommendList);


    List<Diagnosis> selectDiagnosisByRecommendIdListReturnRecommendId(@Param("recommendList") List<Long> recommendList);

    MedicationRecom getLastChineseUsage(@Param("recomType") Integer recomType,
                                        @Param("doctorId") Long doctorId,
                                        @Param("patientId") Long patientId);

    List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("timeFrom") String timeFrom, @Param("timeTo") String timeTo);

    List<MedicationRecommendDTO> getRecomDTOByRequest(@Param("ucPatientIdList") List<Long> ucPatientIdList, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo") LocalDateTime timeTo);

    Long getRecentDiagnosisInfo(@Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId);

    RecomSignExceptionBO getSignExceptionRecomByRecomId(@Param("recomId")Long recomId);

    List<QueryEffectiveRecommendVO> queryRecommendBaseInfoByParentSn(@Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO);


    List<Long> selectNonZeroRequireIdsBySerialNumbers( @Param("serialNumbers") List<String> instanceSns);
}
