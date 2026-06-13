package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.dto.prescription.OfflinePrescriptionTimeDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineListDaDTO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.InitUploadOfflinePresVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailDalVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailImlVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineListDalVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineSimpleVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionVO;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 线下处方表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface IDrMedicationRecomOfflineService extends IService<DrMedicationRecomOffline> {

    /**
     * 处方-医生端-线下处方上传提交接口
     *
     * @param presOfflineSubmitDTO
     * @return
     */
    CommonResponse<Void> prescriptionOfflineSubmit(PresOfflineSubmitDTO presOfflineSubmitDTO);


    /**
     * 线下病历关联生成线下处方
     * @param presOfflineSubmitDTO
     * @return
     */
    CommonResponse<String> prescriptionOfflineRelation(PresOfflineSubmitDTO presOfflineSubmitDTO);

    /**
     * 线下病历关联生成线下处方，返回线下处方信息
     */
    PresOfflineSubmitDTO prescriptionOfflineGetPresOfflineSubmitDTO(PresOfflineSubmitDTO param);


    /**
     * 更新线下处方信息
     * @param presOfflineSubmitDTO
     * @return
     * @exception BusinessException
     */
    CommonResponse<Void> updateOfflinePrescription(PresOfflineSubmitDTO presOfflineSubmitDTO) throws BusinessException;

    /**
     * emr关联更新线下处方
     */
    PresOfflineSubmitDTO emrUpdateOfflinePrescription(PresOfflineSubmitDTO param);

    /**
     * 处方-医助端-线下处方列表接口
     *
     * @param presOfflineListDaDTO
     * @return
     */
    CommonResponse<PageResult<PresOfflineListDalVO>> prescriptionOfflineListDa(PresOfflineListDaDTO presOfflineListDaDTO);

    /**
     * 处方-医助端-线下处方详情接口
     *
     * @param presOfflineId
     * @return
     */
    CommonResponse<PresOfflineDetailDalVO> prescriptionOfflineDetailDa(Long presOfflineId);

    /**
     * 处方-医助端-线下处方活动修改接口
     *
     * @param presOfflineId
     * @param activityTemplateId
     * @return
     */
    CommonResponse<Void> prescriptionOfflineModify(Long presOfflineId, Long activityTemplateId);

    /**
     * 处方-IM页-线下处方详情接口
     *
     * @param presOfflineId
     * @return
     */
    CommonResponse<PresOfflineDetailImlVO> prescriptionOfflineDetailIm(Long presOfflineId);

    /**
     * 处方-医生端-线下处方上传初始化接口
     *
     * @param patientId
     * @return
     */
    CommonResponse<InitUploadOfflinePresVO> prescriptionOfflineInitUpload(Long patientId);

    /**
     * 查询活动列表
     * @return
     */
    CommonResponse<List<ActivityTemplateBO>> getActivityList();

    /**
     * 根据处方笺编号查询
     *
     * @param serialNumber
     * @return
     */
    DrMedicationRecomOffline getPresBySerialNumber(String serialNumber);

    /**
     * 处方-医助端-线下处方详情接口-处方笺编号
     *
     * @param serialNumber
     * @return
     */
    CommonResponse<PresOfflineDetailDalVO> offlineDetail(String serialNumber);

    /**
     * 处方-查询线下处方基本信息接口-处方笺编号
     *
     * @param serialNumber
     * @return
     */
    CommonResponse<PresOfflineSimpleVO> offlineSimpleBySerial(String serialNumber);

    /**
     * 根据患者id和医生id，获取最新的线下处方信息
     *
     * @param ucDoctorId 账户中心的医生id
     * @param ucPatientId 账户中心的患者id
     * @return 线下处方信息
     * @author liuqiuyi
     * @date 2022/6/17 15:20
     */
    DrMedicationRecomOffline getLastRecomByUcId(Long ucPatientId, Long ucDoctorId, Long patientProfileId);

    /**
     * 根据患者id和医生id【非用户中心id】，获取最新的线下处方信息
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return {@link DrMedicationRecomOffline}
     */
    DrMedicationRecomOffline getLastRecomByDoctorPatientId(Long doctorId, Long patientId);

    PageVO<OfflinePrescriptionVO> getOfflinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO);

    /**
     * 通过时间段查询 患者 线下处方 SN
     * @param timeFrom 开始时间
     * @param timeTo 结束时间
     * @param ucPatientId 患者用户中心ID
     * @param businessId 记录人ID
     * @param uploadType 上传人类型 1-患者 2-医生 3-销售 4-医生助手
     * @return 编号List
     */
    List<String> getSnByTime(LocalDateTime timeFrom, LocalDateTime timeTo, Long ucPatientId, Long businessId, Integer uploadType);

    /**
     * 通过SN查询用药时间
     * @param snList 线下处方编号
     * @return 用药时间
     */
    List<OfflinePrescriptionTimeDTO> getOfflinePrescriptionTimeDTOBySn(Collection<String> snList);

    OfflinePrescriptionDetailVO getOfflinePrescriptionDetail(String serialNumber, Long prescriptionOfflineId, Integer verificationIdentity);


    /**
     * 校验线下病历对应的处方是否发送过随访
     * @param caseIds
     * @return
     */
    List checkSurvey(List<String> caseIds);

    /**
     * 根据医生id获取建档的线下患者id
     *
     * @param doctorId 医生老id
     * @return
     */
    List<Long> getOfflinePatientIdArchiveListByDoctorId(Long doctorId);

    List<RecomMaxEndTimeVO> getOfflineDrugByDoctorIdAndDate(Long doctorId);

    /**
     * 获取处方笺
     * @param param
     */
    String getSerialNumber(PresOfflineSubmitDTO param);

    List<MedicationDealDTO> getInitMedicationOffRecomListByDate(String startDate, String endDate);

    DrMedicationRecomOffline getPresById(Long id);

    DrMedicationRecomOffline getOfflinePrescriptionByOfflineCaseId(String offlineCaseId);
}
