package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.PreOrSupMedicalRecordsRequest;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.request.prescription.RecomQueryRequest;
import com.drstrong.health.common.response.PreOrSupMedicalRecordsResponse;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.postsale.model.dto.PrescriptionPostsaleStatusDTO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.DoctorWorkDetailBO;
import com.naiterui.ehp.bp.bo.recommend.*;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.controller.request.DoctorRecommendListRequest;
import com.naiterui.ehp.bs.recommend.controller.request.HealthRecommendInvalidRequest;
import com.naiterui.ehp.bs.recommend.controller.request.RecommendRepealVerifyRequest;
import com.naiterui.ehp.bs.recommend.dto.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.RecommendRepealVerifyDTO;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.recom.SimpleRecomDiagnosisVO;
import org.apache.ibatis.annotations.Param;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 推荐用药相关
 *
 * @version 2017年7月27日 by wangchuan
 * @Description
 */
public interface IRecomService {


    /**
     * 根据医生ID以及其实结束时间获取医生推荐数量
     * IRecomService.getDrNumByDr()
     *
     * @param doctorId
     * @param start
     * @param end
     * @param status   推荐用药是否购药，0：未购，1：已购
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    Integer getDrNumByDr(Long doctorId, Date start, Date end, Integer status);

    /**
     * 获取推荐VO
     * IRecomService.getRecomVO()
     *
     * @param recomId
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    MedicationRecomBO getRecomVO(Long recomId);

    List<MedicationRecomBO> getRecomVOBySerialNumberList(List<String> recomSerialNumbers);

    /**
     * 获取指定日期范围类的推荐
     * IRecomService.getSpecifydayRecom()
     *
     * @param recomStatus
     * @param start
     * @param end
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    List<MedicationRecomBO> getSpecifydayRecom(Integer recomStatus, Date start, Date end);

    /**
     * 根据推荐ID集合查询对应医生id集合
     * IRecomService.getRecomDoctorInviter()
     *
     * @param recomIds
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    Set<Long> getRecomDoctorInviter(Set<Long> recomIds);

    /**
     * 获取推荐记录VO
     * IRecomService.getMedicationRecomByIds()
     *
     * @param ids
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    List<MedicationRecomBO> getMedicationRecomByIds(Set<Long> ids);

    /**
     * 批量获取处方信息
     *
     * @author liuqiuyi
     * @date 2023/2/15 15:36
     */
    List<MedicationRecomExtendBO> listRecom(Set<Long> recomIds);

    /**
     * 患者APP-获取医生推荐列表
     * IRecomService.getRecomDrugList()
     *
     * @param patientId
     * @param doctorId
     * @param consultId
     * @param page
     * @param num
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    PageVO<MedicationRecomPaBO> getRecomDrugList(Long patientId, Long doctorId, Long consultId, int page, int num);
    
    /**
     * 推荐成单同步状态，并发购买或取消通知，代替
     *
     * @param orderInfoBO
     *
     * @throws BusinessException
     * @Author gongbaoqiang
     * @Date 2018年10月19日
     * @since 3.4.0
     */
    void updateOrderRecom(RecomOrderInfoBO orderInfoBO) throws BusinessException;
    void updateRefundRecom(MedicationRecomBO medicationRecomBO) throws BusinessException;

    void updateRefundRecomBySn(Collection<PrescriptionPostsaleStatusDTO> dtoList);

    void updateRefundRecomById(Collection<PrescriptionPostsaleStatusDTO> dtoList);
    /**
     * 获取推荐处方信息
     * IRecomService.getPrescriptionList()
     *
     * @param orderId
     * @param doctorId
     * @param recomIds
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    List<DrPointPrescriptionBO> getPrescriptionList(Long orderId, Long doctorId, String recomIds);

    /**
     * 推荐处方CRM审核确认
     * IRecomService.saveCrmRecomConfirm()
     *
     * @param recomId        推荐单ID
     * @param pharmacistName 药师姓名
     * @param time           审核时间
     * @param status         审核结果-2:审核成功，3:审核失败
     * @param desc           审核结果描述
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    void saveCrmRecomConfirm(Long recomId, String pharmacistName, Long time, Integer status, String desc) throws BusinessException;

    /**
     * 获取用药记录列表
     * IRecomService.getRecomSearchPage()
     *
     * @param doctorId
     * @param key         患者关键字
     * @param pageVO
     * @param showPartBuy 是否显示少购状态
     *
     * @return
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    PageVO<RecomLiteVO> getRecomSearchPage(Long doctorId, String key, PageParamVO pageVO, boolean showPartBuy) throws BusinessException;

    PageVO<RecomLiteVO> getRecomSearchPageByBuyStatus(Long doctorId, String key, PageParamVO pageVO, Integer buyStatus, boolean showPartBuy) throws BusinessException;

    /**
     * 获取用药记录详情
     * IRecomService.getRecomSearchDetail()
     *
     * @param recomId
     * @param doctorId
     * @param showPartBuy 是否显示少购状态
     *
     * @return
     *
     * @throws BusinessException
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    RecomDetailVO getRecomSearchDetail(Long recomId, Long doctorId, boolean showPartBuy) throws BusinessException;


    PageVO getHealthSearchPage(Long doctorId, String key, Integer buyStatus,PageParamVO pageVO, String _v) throws BusinessException;

    RecomDetailVO getHealthSearchDetail(Long recomId, Long doctorId) throws BusinessException;


    /**
     * 获取续方详情
     * IRecomService.getRepeatPrescription()
     *
     * @param doctorId
     * @param recommendId
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2017年12月19日
     * @since 2.14
     */
    MedicationPrescriptionVO getRepeatPrescription(Long doctorId, Long recommendId) throws BusinessException;

    /**
     * 删除续方
     * IRecomService.deleteRecom()
     *
     * @param doctorId
     * @param recommendId
     *
     * @throws BusinessException
     * @Date 2017年12月21日
     * @since 2.14
     */
    void deleteRecom(Long doctorId, Long recommendId) throws BusinessException;

    /**
     * 获取医生备案推药状态
     * IRecomService.getDoctorRecord()
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年3月29日
     * @since 2.16
     */
    RecomRecordVO getDoctorRecord(Long doctorId) throws BusinessException;

    /**
     * 获取处方的审核通过率
     * @param doctorId
     * @return
     */
    public DrBaseBusinessDataBO getDrBaseBusinessData(Long doctorId);

    /**
     * 处方作废
     * @param recomId
     */
    ResponseVO<RecomInvalidResultBO> cancelRecomById(Long recomId, String messageId) throws BusinessException;

    /**
     * 获取医生当月处方通过数目
     * @param doctorId
     * @return
     */
    DoctorWorkDetailBO getRecommendData(Long doctorId);

    /**
     * 处方作废前校验
     *
     * @param recomId
     * @return
     * @throws BusinessException
     */
    MedicationRecom verifyRecomByRecomId(Long recomId, Boolean checkOrderStatusAndExpireAt) throws BusinessException;

    /**
     * 处方作废V2
     * @param recomId
     * @param groupId
     * @return
     * @throws BusinessException
     */
    ResponseVO<RecomInvalidResultBO> invalidRecomById(Long recomId, Long groupId) throws BusinessException;


    /**
     * 处方作废V3 接入健康商城
     *
     * @param recomId
     * @param groupId
     * @return
     * @throws BusinessException
     */
    ResponseVO<RecomInvalidResultBO> invalidRecomHealthMall(Long recomId, Long groupId, Boolean sendImMessage) throws BusinessException;


    /**
     * 获取医生给患者开具的最近一个月的处方（附带诊断信息，如果多个用逗号分割）
     *
     * @param doctorId
     * @param patientId
     * @return {@link List< SimpleRecomDiagnosisVO>}
     * @author lx
     * @date 2021/12/9 15:19
     */
    List<SimpleRecomDiagnosisVO> getRecomByDoctorIdAndPatientId(@Param("doctorId")Long doctorId, @Param("patientId")Long patientId);

    List<SimpleRecomVO> getRecomByUcDoctorIdAndUcPatientIdAndTime(@Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo")LocalDateTime timeTo);

    List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(@Param("ucDoctorId")Long ucDoctorId, @Param("ucPatientId")Long ucPatientId, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo")LocalDateTime timeTo);

    /**
     * 获取患者某一天的处方/补充诊疗记录
     *
     * @param request
     * @return
     */
    PreOrSupMedicalRecordsResponse getPrescriptionsOrMedicalRecords(PreOrSupMedicalRecordsRequest request);

    String serialNumber(Long recomId, Integer recomType);

    boolean patientIfExistRecom(Long patientId, Long doctorId);


    LatestPrescriptionDoctorDTO getLatestPrescriptionDoctor(Long patientId);

    /**
     * 患者处方列表
     * @param request
     * @return
     */
    PageResult<UnifiedPrescriptionInstanceInfoVO> patientPrescriptionList(QueryPrescriptionRequest request);

    List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(@Param("ucDoctorId")Long ucDoctorId,@Param("ucPatientId") Long ucPatientId,@Param("timeFrom") String timeFrom,@Param("timeTo") String timeTo);

    List<MedicationRecommendDTO> getRecomDTOByRequest(RecomQueryRequest request);

    MedicationRecommendDTO getPrescriptionByRequireId(Long requireId);

    RecommendRepealVerifyDTO recommendRepealVerify(RecommendRepealVerifyRequest recommendRepealVerifyRequest);

    /**
     * 联合处方作废
     *
     * @author liuqiuyi
     * @date 2024/8/29 13:59
     */
    RecomInvalidResultBO recommendInvalid(RecommendRepealVerifyRequest recommendInvalidRequest);

    RecomInvalidResultBO healthRecommendInvalid(HealthRecommendInvalidRequest recommendInvalidRequest);

    /**
     * 医生端 - 处方记录
     *
     * @author liuqiuyi
     * @date 2024/9/12 21:36
     */
    PageVO<RecomLiteVO> doctorRecommendList(ListRecommendByParamDTO listRecommendByParamDTO);

    /**
     * 查询物流信息
     *
     * @author liuqiuyi
     * @date 2024/9/13 16:59
     */
    List<OrderLogisticsInfoVO> shippingList(String prescriptionSn, List<Long> orderIdList);

    /**
     * 根据处方编号查询处方信息
     * @param serialNumbers
     * @return
     */
    List<MedicationRecommendDTO> getRecommendBySerialNumbers(List<String> serialNumbers);

    /**
     * 患者处方中的诊断统计
     *
     * @param patientDiseaseCountRequest
     * @return
     */
    PatientDiseaseCountInfoVo patientRecommendDiseaseCount(PatientDiseaseCountRequest patientDiseaseCountRequest);
}
