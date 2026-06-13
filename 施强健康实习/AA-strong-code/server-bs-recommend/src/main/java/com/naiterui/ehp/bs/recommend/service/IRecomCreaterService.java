package com.naiterui.ehp.bs.recommend.service;


import java.util.List;
import java.util.Map;

import cn.hutool.core.lang.Pair;
import com.drstrong.health.common.request.prescription.PrescriptionInstancePushReq;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordDoctorBO;
import com.naiterui.ehp.bp.bo.im.DoctorsMedicalRecordBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationBoxVO;
import com.naiterui.ehp.bs.recommend.vo.RecomResultVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.crm.RecomSyncParamVO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecordHospitalDTO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;

public interface IRecomCreaterService {

    /**
     * 对老的开方逻辑进行抽取，将controller层的逻辑都放在service中
     *
     * @author liuqiuyi
     * @date 2025/11/19 12:03
     */
    RecomVO safeSaveRecom(Long doctorId, RecomParamVO vo) throws BusinessException;

    /**
     * 保存推荐单
     * RecomServiceImpl.saveRecom()
     *
     * @param doctorId
     * @param vo
     *
     * @return
     *
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月1日
     * @since 2.9.0
     */
    RecomVO saveRecom(Long doctorId, RecomParamVO vo, RecomEsignDTO recomEsignDTO, Long ucUserId) throws BusinessException;

    /**
     * 发送推荐
     * IRecomCreaterService.saveRecomConfirm()
     *
     * @param doctorId
     * @param recomId
     * @param force
     *
     * @return
     *
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月8日
     * @since 2.9.0
     */
    RecomResultVO saveRecomConfirm(Long doctorId, Long recomId, Boolean force, String recordId, String uniqueId) throws BusinessException;

    /**
     * 开启医患的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/13 21:11
     */
    void startDiseaseCourseCycle(MedicationRecom recom, Pair<PrescriptionInstanceRelation, PrescriptionInstanceRelation> instanceRelationPair);

    /**
     * 处方信息同步CRM
     * RecomCreaterServiceImpl.syncRecomToCrm()
     *
     * @param crmSync
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    void syncRecomToCrm(RecomSyncParamVO crmSync);

    /**
     * 构建处方病例对象
     * IRecomCreaterService.buildSyncMedicalRecordBO()
     *
     * @param recomInfo
     *
     * @return
     *
     * @Date 2018年6月4日
     * @since 2.18
     */
    MedicalRecordBO buildSyncMedicalRecordBO(DrMedicationRecomInfo recomInfo, MedicationRecom recom);

    /**
     * 构建病历消息
     * IRecomCreaterService.buildRecordMessage()
     *
     * @param messageBO
     * @param bo
     *
     * @Author lichaopi
     * @Date 2018年6月29日
     * @since 1.0.0
     */
    void buildRecordMessage(DoctorsMedicalRecordBO messageBO, MedicalRecordDoctorBO bo);

    /**
     * 获取医生科室信息
     *
     * @param userInfo       医生信息
     * @param recordHospital 医生备案医院信息
     *
     * @return
     *
     * @throws BusinessException
     * @Author gongbaoqiang
     * @Date 2018年10月16日
     * @Version 3.4.0
     */
    String getDepartmentName(RecomUserInfoBO userInfo, RecordHospitalDTO recordHospital) throws BusinessException;

    /**
     * 保存处方文件
     *
     * @param name
     * @param path
     * @param recomId
     * @param type
     */
    void savePrescriptionFile(String name, String path, Long recomId, Integer type);

    /**
     * 保存处方文件
     *
     * @param userInfo
     * @param recom
     * @param info
     * @param details
     * @return
     */
    String savePrescriptionFile(RecomUserInfoBO userInfo, MedicationRecom recom, DrMedicationRecomInfo info, List<RecomItemParamVO> details);

    /**
     * 根据处方ID & 类型获取处方图信息
     *
     * @param recomId
     * @param type
     *
     * @return
     */
    RecommPrescription getByRecomIdAndType(Long recomId, Integer type);

    List<MedicationBoxVO> getProductList(Map<Long, Integer> skuInfo, Integer agencyId);

    /**
     * 获取药品信息
     */
    List<MedicationBoxVO> getMedicationList(List<Long> skuIds);


    MedicationRecomBO getRecomVO(Long recomId);

    /**
     * 发送推荐单V2
     * @param doctorId
     * @param recomId
     * @param force
     * @param consultId
     * @param _v
     * @return
     * @throws BusinessException
     */
    RecomResultVO saveRecomConfirmIm(Long doctorId ,Long recomId, Boolean force, Long consultId) throws BusinessException;

    String eSignLink(RecomEsignDTO recomEsignDTO);

    void relationCase(MedicationRecom recom, List<MedicationRecomDetail> detail, List<DrMedicationRecomDiagnosis> diagnosisByRecomId);

    /**
     * 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id..如果不能完全替换，则抛出错误
     *
     * @author liuqiuyi
     * @date 2023/5/18 20:32
     */
    void replaceWesternDiagnosisIdOrThrowError(List<DiagnosisRecomVO> diagnosisInfoList);

    /**
     * 发送推荐单V3
     *
     * @param pushReq
     * @return
     * @throws BusinessException
     */
    RecomResultVO saveWesternMedicineConfirmPush(PrescriptionInstancePushReq pushReq) throws BusinessException;


    /**
     * 西药处方实例IM消息发送
     */
    MsgVO sendWesternPreInstanceImMsg(MedicationRecom recom, DrMedicationRecomInfo recomInfo, boolean pharmacistAudit, String msgId, Boolean isAutoRequire);


    void relationMedicalRecord(MedicationRecom recom, List<DrMedicationRecomDiagnosis> diagnosis);
}