/**
 *
 */
package com.naiterui.ehp.bs.doctor.remote;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.bo.data.remind.MedicationRemindNotifyBO;
import com.naiterui.ehp.bp.bo.data.remind.NotifyBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordScreenBO;
import com.naiterui.ehp.bp.bo.emr.RecordRecomIdBO;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bp.utils.net.RestHttpUtil;
import com.naiterui.ehp.bp.utils.net.rpc.NaiteruiResultTransfer;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.remote.result.NaiteruiResultTeansfer;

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
    private NaiteruiResultTeansfer naiteruiResultTeansfer;

    @Autowired
    private NaiteruiResultTransfer naiteruiResultTransfer;

    @Override
    public Integer getRequiredFlag() throws BusinessException {
        String url = remoterConfig.getEmrRecordRequired();
        return naiteruiResultTransfer.post2Bean(url, "", Integer.class);
    }


    /**
     * 【改造为Feign】
     * @param recomIds
     * @return
     * @throws BusinessException
     */
    @Override
    public List<RecordRecomIdBO> getRecordIdListByRecomIdList(String recomIds) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        params.put("recomIds", recomIds);
        String url = remoterConfig.getEmrRecordIdUrl();
        try {
            return naiteruiResultTransfer.post2List(url, params, RecordRecomIdBO.class);
        } catch (BusinessException e) {
            LOGGER.error("查询病历id列表错误");
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }


    /**【接口已弃用】
     * 获取通知列表
     * IRemoter.getNotifyBOList()
     * @Author YongYang
     * @Date 2018年3月31日
     * @since 1.0.0
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public List<NotifyBO> getNotifyBOList(Long startTime, Long endTime) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        params.put("startTime", startTime + "");
        params.put("endTime", endTime + "");
        String url = remoterConfig.getDataRemindNotifyList();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        return naiteruiResultTeansfer.transferHttpVO2List(url, params, resultVO, NotifyBO.class);

    }

    /**【接口已弃用】
     * 获取通知的患者列表
     * IRemoter.getPatientDrung()
     * @Author YongYang
     * @Date 2018年3月28日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     */
    @Override
    public MedicationRemindNotifyBO getPatientDrung(String notifyId) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        params.put("notifyId", notifyId);
        String url = remoterConfig.getDataRemindPatienList();
        HttpVO resultVO = HttpClientUtil.doMapParamPost(url, params);
        return naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, MedicationRemindNotifyBO.class);
    }

    /**
     * 【已改为feign】
     * @param doctorId
     * @param patientId
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public List<MedicalRecordScreenBO> getScreenList(Long doctorId, Long patientId) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        params.put("doctorId", doctorId + "");
        params.put("patientId", patientId + "");
        String requestUrl = remoterConfig.getScreenQueryUrl();
        return naiteruiResultTransfer.post2List(requestUrl, params, MedicalRecordScreenBO.class);
    }

    /**
     * 【im接口 已弃用】
     * @param patientId
     * @param doctorId
     * @throws BusinessException
     */
    @Override
    public void remindPatinetSend(Long patientId, Long doctorId) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId + "");
        params.put("doctorId", doctorId + "");
        String url = remoterConfig.getRemindPatientSendUrl();
        HttpVO httpVO = HttpClientUtil.doMapParamPost(url, params);
        if (httpVO == null || httpVO.getStatus() != HttpStatus.SC_OK) {
            // int status = httpVO != null ? httpVO.getStatus() : 0;
            LOGGER.error("提醒患者发送病历错误,patientId:{},doctorId:{}", patientId, doctorId);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
    }


    /**
     * 【已改为feign】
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
    public Integer judgeOneself(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws BusinessException {
        Map<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("patientId", String.valueOf(patientId));
        paramMap.put("name", name);
        paramMap.put("gender", gender + "");
        paramMap.put("age", age + "");
        paramMap.put("ageUnit", ageUnit);
        String url = remoterConfig.getJudgeOneselfUrl();
        Integer flag = naiteruiResultTransfer.post2Bean(url, paramMap, Integer.class);
        return flag;
    }


    /**
     * ！！！！！！！！！！！！！！！！！！！！！！找不到接口
     * @param doctorId
     * @param labelTypes
     *
     * @throws BusinessException
     */
    @Override
    public void addDoctorLabel(Long doctorId, String labelTypes) throws BusinessException {
        Map<String, String> params = new HashMap<>();
        params.put("labelTypes", labelTypes);
        params.put("doctorId", doctorId + "");
        String url = remoterConfig.getDoctorLabelUrl();
        HttpVO httpVO = HttpClientUtil.doMapParamPost(url, params);
        if (httpVO == null || httpVO.getStatus() != HttpStatus.SC_OK) {
            LOGGER.error("给医生添加标签错误,labelTypes:{},doctorId:{}", labelTypes, doctorId);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
    }

    /**
     * 【已改为feign】
     * @param codeType 业务类型
     * @param doctorId 医生id
     *
     * @return
     */
    @Override
    public String getInviteCodeUrl(PaQrCodeEnum codeType, Long doctorId) {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("codeType", codeType.getValue());
        paramMap.put("scene", doctorId.toString());
        ResponseEntity<ResponseVO<String>> responseEntity = RestHttpUtil.get()
                                                                        .url(remoterConfig.getInviteCodeUrl())
                                                                        .paramMap(paramMap)
                                                                        .execute(new ParameterizedTypeReference<ResponseVO<String>>() {
                                                                        });
        ResponseVO<String> responseVO = responseEntity.getBody();
        return Optional.ofNullable(responseVO).map(r -> responseVO.getData().get(0)).orElse(null);
    }

}
