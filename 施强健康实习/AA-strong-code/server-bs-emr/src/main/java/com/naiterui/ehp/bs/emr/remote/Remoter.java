package com.naiterui.ehp.bs.emr.remote;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisParamBO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.im.DoctorsMedicalRecordBO;
import com.naiterui.ehp.bp.bo.im.MessageSendResultBO;
import com.naiterui.ehp.bp.bo.im.NotifyRevisitBO;
import com.naiterui.ehp.bp.bo.patient.FamilyBO;
import com.naiterui.ehp.bp.bo.patient.PersonalDoctorBO;
import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bp.utils.net.rpc.NaiteruiResultTransfer;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;

/**
 * @author guoyongxiang
 * @since 2.12.0
 */
@Service
public class Remoter implements IRemoter {

    private static Logger LOGGER = LoggerFactory.getLogger(Remoter.class);

    @Autowired
    private RemoterConfig remoterConfig;
    @Autowired
    private NaiteruiResultTransfer naiteruiResultTransfer;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private IPatientFeignClient patientFeignClient;

    @Autowired
    private IRecommendFeignClient recommendFeignClient;

    @Override
    public RecomUserInfoBO getUserInfo(Long doctorId, Long patientId, boolean fetchNickname) throws BusinessException {
//        Map<String, String> paramMap = new HashMap<>(3);
//        if (doctorId != null) {
//            paramMap.put("doctorId", doctorId + "");
//        }
//        if (patientId != null) {
//            paramMap.put("patientId", patientId + "");
//        }
        Integer fetchStatus = fetchNickname ? CommonConstant.FETCH_PT_NICKNAME_TRUE : CommonConstant.FETCH_PT_NICKNAME_FALSE;
//        // 是否获取昵称
//        paramMap.put("fetchNickname", String.valueOf(fetchStatus));
//        String url = this.remoterConfig.getUserInfoUrl();
//        return this.naiteruiResultTransfer.post2Bean(url, paramMap, RecomUserInfoBO.class);

        return doctorFeignClient.getUserInfoForRecom(doctorId, patientId, fetchStatus);
    }

    /**
     * 【改为Feign】
     * @param doctorId
     * @param token
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public boolean checkDrToken(String doctorId, String token) throws BusinessException {
        boolean result = false;

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("doctorId", doctorId);
        paramMap.put("token", token);

        String url = this.remoterConfig.getCheckDrTokenUrl();

        try {
//            result = this.naiteruiResultTransfer.post2Bean(url, paramMap, Boolean.class);
            result = doctorFeignClient.checkToken(Long.valueOf(doctorId), token);
        } catch (Exception e) {
            LOGGER.error("[用户登录校验-医生APP] checkDrToken ERROR ;", e);
        }

        return result;
    }


    /**
     * 【已弃用 改造为Feign】
     * @param doctorId    医生id
     * @param patientId   患者id
     * @param patientName 患者姓名
     *
     * @param gender
     * @param age
     * @param ageUnit
     * @return
     * @throws BusinessException
     */
    @Override
    public Boolean saveRemarkName(Long doctorId, Long patientId, String patientName, Integer gender, Integer age, String ageUnit)
            throws BusinessException {
//        Map<String, String> params = new HashMap<>();
//        if (doctorId != null) {
//            params.put("doctorId", String.valueOf(doctorId));
//        }
//        if (patientId != null) {
//            params.put("patientId", String.valueOf(patientId));
//        }
//        params.put("patientName", patientName);
//        params.put("gender", gender + "");
//        params.put("age", age + "");
//        params.put("ageUnit", ageUnit);
//        // 请求医生服务
//        HttpVO response = HttpClientUtil.doMapParamPost(this.remoterConfig.getPatientRemarknameSaveUrl(), params);
//        // 回复结果
//        String data = response.getData();
//        JsonNode responseNode;
//        try {
//            responseNode = JacksonMapper.toNode(data);
//        } catch (IOException e) {
//            LOGGER.error("备注名反写，json解析异常", e);
//            throw new BusinessException(ExceptionCodes.HTTP_ERR, e);
//        }
//        // 判断业务状态
//        JsonNode codeNode = responseNode.get("code");
//        if (codeNode == null) {
//            LOGGER.info("saveRemarkName, code is null, data:{}", data);
//            throw new BusinessException(ExceptionCodes.HTTP_ERR);
//        }
//
//        // 业务异常code
//        int code = codeNode.asInt();
//        if (code != ExceptionCodes.SUCCESS) {
//            LOGGER.info("saveRemarkName, Business exception, data:{}", data);
//            throw new BusinessException(code);
//        }
//        return responseNode.get("data").get(0).asBoolean();

        return doctorFeignClient.saveRemarkName(doctorId, patientId, patientName, gender, age, ageUnit);
    }

    @Override
    public FamilyBO getFamilyByID(Long familyId) throws BusinessException {
//        Map<String, String> paramMap = new HashMap<>();
//        paramMap.put("familyId", String.valueOf(familyId));
//
//        String url = this.remoterConfig.getPatientFamilyUrl();
//        return this.naiteruiResultTransfer.post2Bean(url, paramMap, FamilyBO.class);
        return patientFeignClient.detail(familyId);
    }

    @Override
    public List<PersonalDoctorBO> getPersonalDoctorList(Long patientId) throws BusinessException {
//        Map<String, String> paramMap = new HashMap<>();
//        paramMap.put("patientId", String.valueOf(patientId));
//
//        String url = this.remoterConfig.getPersonalDoctorListUrl();
//        return this.naiteruiResultTransfer.post2List(url, paramMap, PersonalDoctorBO.class);
        return patientFeignClient.count(patientId);
    }

    /**
     * 【调用接口已弃用】
     * @param patientId
     * @param doctorId
     * @param caseId
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public Integer sendImCase(Long patientId, Long doctorId, String caseId) throws BusinessException {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("patientId", String.valueOf(patientId));
        paramMap.put("doctorId", String.valueOf(doctorId));
        paramMap.put("caseId", caseId);

        String url = this.remoterConfig.getSendImPatientCase();
        return this.naiteruiResultTransfer.post2Bean(url, paramMap, Integer.class);
    }

    /**
     * 【调用接口已弃用】
     * @param revisitBo
     * @throws BusinessException
     */
    @Override
    public void notifyRevisitIM(NotifyRevisitBO revisitBo) throws BusinessException {
        String body = JSON.toJSONString(revisitBo);
        String url = this.remoterConfig.getSendNotityRevisit();
        HttpVO response = HttpClientUtil.doPost(url, body);
        // 回复结果
        String data = response.getData();
        JsonNode responseNode;
        try {
            responseNode = JacksonMapper.toNode(data);
        } catch (IOException e) {
            LOGGER.error("复诊提醒，json解析异常", e);
            throw new BusinessException(ExceptionCodes.HTTP_ERR, e);
        }
        // 判断业务状态
        JsonNode codeNode = responseNode.get("code");
        if (codeNode == null) {
            LOGGER.info("复诊提醒, code is null, data:{}", data);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }

        // 业务异常code
        int code = codeNode.asInt();
        if (code != ExceptionCodes.SUCCESS) {
            LOGGER.info(" data:{}", data);
            throw new BusinessException(code);
        }
    }

    /**
     * 【改造为Feign】
     * @param patientId
     * @param name
     * @param gender
     * @param age
     * @param ageUnit
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public Integer judgeFamily(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws BusinessException {
//        Map<String, String> paramMap = new HashMap<>();
//        paramMap.put("patientId", String.valueOf(patientId));
//        paramMap.put("name", name);
//        paramMap.put("gender", gender + "");
//        paramMap.put("age", age + "");
//        paramMap.put("ageUnit", ageUnit);
//        String url = this.remoterConfig.getPatientFamilyRelation();
//        return this.naiteruiResultTransfer.post2Bean(url, paramMap, Integer.class);
        return patientFeignClient.judgeFamily(patientId, name, gender, age, ageUnit);
    }

    /**
     * 【改造为Feign】
     * @param patientId
     * @param visitTime
     *
     * @throws BusinessException
     */
    @Override
    public void asyncDelRebuyNotice(Long patientId, Date visitTime) throws BusinessException {
//        Map<String, String> paramMap = new HashMap<>();
//        paramMap.put("patientId", String.valueOf(patientId));
        String visitTimeStr = DateUtil.formatDate(visitTime, DateUtil.DAY_TIME_FORMAT);
//        paramMap.put("visitTime", visitTimeStr);
//        String callUrl = this.remoterConfig.getRebuyNoticeRemoveUrl();
//        RpcHttpUtils.asyncCallPost(callUrl, paramMap);
        recommendFeignClient.removeUnsend(patientId, visitTimeStr);
    }

    /**
     * 【已弃用】
     * @param doctorsMedicalRecordBO
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public MessageSendResultBO sendDoctorRecord(DoctorsMedicalRecordBO doctorsMedicalRecordBO) throws BusinessException {
        String url = this.remoterConfig.getImSendDoctorRecordUrl();
        String body = JSON.toJSONString(doctorsMedicalRecordBO);
        return this.naiteruiResultTransfer.post2Bean(url, body, MessageSendResultBO.class);
    }

    /**
     * 改为feign调用
     * @param diagnosis
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public RecomDiagnosisBO getRecomICD10(List<String> diagnosis) throws BusinessException {
//        String url = this.remoterConfig.getRecommendIcd10Diagnosis();
//        Map<String, Object> params = new HashMap<>(1);
//        params.put("diagnosis", diagnosis);
//        String body = JSON.toJSONString(params);
//        return this.naiteruiResultTransfer.post2Bean(url, body, RecomDiagnosisBO.class);
        RecomDiagnosisParamBO recomDiagnosisParamBO = new RecomDiagnosisParamBO();
        recomDiagnosisParamBO.setDiagnosis(diagnosis);
        return recommendFeignClient.getStandardDiagnosisList(recomDiagnosisParamBO);
    }

}
