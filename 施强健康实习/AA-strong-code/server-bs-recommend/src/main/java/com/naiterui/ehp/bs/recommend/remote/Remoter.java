package com.naiterui.ehp.bs.recommend.remote;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.bo.cms.DrRecordAuthorityBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.params.RevisitNoticeParamBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.remote.result.NaiteruiResultTeansfer;
import com.naiterui.ehp.bs.recommend.vo.dto.IMRecomSendDTO;
import com.naiterui.ehp.bs.recommend.vo.dto.IMSendResultDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author guoyongxiang
 * @since 2.9.0
 */
@Service
public class Remoter implements IRemoter {

    private static Logger LOGGER = LoggerFactory.getLogger(Remoter.class);

    @Autowired
    private RemoterConfig remoterConfig;

    @Autowired
    private NaiteruiResultTeansfer naiteruiResultTeansfer;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    private HttpVO syncPost(String url, Map<String, String> paramMap) throws BusinessException {
        HttpVO resultVO;
        try {
            resultVO = RpcHttpUtils.syncCallPost(url, paramMap);
        } catch (Exception e) {
            throw new BusinessException(ExceptionCodes.HTTP_ERR, e);
        }
        return resultVO;
    }

    private HttpVO syncPost(String url, String params) throws BusinessException {
        HttpVO resultVO;
        try {
            resultVO = RpcHttpUtils.syncCallPost(url, params);
        } catch (Exception e) {
            throw new BusinessException(ExceptionCodes.HTTP_ERR, e);
        }
        return resultVO;
    }

    @Override
    public RecomUserInfoBO getUserInfo(Long doctorId, Long patientId, boolean... fetchNickname) throws BusinessException {
        RecomUserInfoBO userInfo;
        if (ObjectUtil.isNotNull(patientId) && NumberUtil.equals(0L, patientId)) {
            patientId = null;
        }
        // 默认获取昵称
        boolean fetchBool = true;
        if (fetchNickname.length > 0) {
            fetchBool = fetchNickname[0];
        }
        Integer fetchStatus = fetchBool ? CommonConstant.FETCH_PT_NICKNAME_TRUE : CommonConstant.FETCH_PT_NICKNAME_FALSE;
        // 是否获取昵称
        userInfo = doctorFeignClient.getDoctorAndPatientInfo(doctorId, patientId, fetchStatus);
        return userInfo;
    }

    /**
     * 【已弃用】
     * @param recomSendDTO
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public IMSendResultDTO sendRecomMessage(IMRecomSendDTO recomSendDTO) throws BusinessException {

        String params;
        try {
            params = JacksonMapper.toJson(recomSendDTO);
        } catch (JsonProcessingException e) {
            LOGGER.warn("json转换异常param:{}", recomSendDTO.toString(), e);
            throw new BusinessException(ExceptionCodes.JSON_ERROR, e);
        }

        String url = this.remoterConfig.getImSendRecomUrl();
        HttpVO resultVO = this.syncPost(url, params);
        IMSendResultDTO recomSendResultDTO = this.naiteruiResultTeansfer.transferHttpVO2Bean(url, params, resultVO, IMSendResultDTO.class);
        return recomSendResultDTO;
    }

    /**
     * 【已弃用】
     * @param consultSessionId
     *
     * @throws BusinessException
     */
    @Override
    public void updateConsultSessionRecomFlag(Long consultSessionId) throws BusinessException {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("consultSessionId", consultSessionId + "");
        String url = this.remoterConfig.getDrUpdateSessionRecomFlag();
        this.syncPost(url, paramMap);
    }

    /**
     *【接口已弃用】
     * @param doctorId
     *
     * @return
     * @throws BusinessException
     */
    @Override
    public DrRecordAuthorityBO getRecordInfoByDoctorId(Long doctorId) throws BusinessException {
        if (doctorId == null) {
            return null;
        }
        String callUrl = this.remoterConfig.getRecomRecordInfoUrl();
        StringBuilder builder = new StringBuilder();
        builder.append(callUrl);
        builder.append("?doctorId=");
        builder.append(doctorId);
        HttpVO resultVO = HttpClientUtil.doGet(builder.toString(), 0, null, null);
        DrRecordAuthorityBO recordBO = this.naiteruiResultTeansfer.transferHttpVO2Bean(builder.toString(), "", resultVO, DrRecordAuthorityBO.class);

        return recordBO;
    }

    @Override
    public boolean checkRevisitNotice(Long doctorId, Long patientId, Date startDate, Date endDate) throws BusinessException {
        RevisitNoticeParamBO revisitNoticeParamBO = new RevisitNoticeParamBO();
        revisitNoticeParamBO.setDoctorId(doctorId);
        revisitNoticeParamBO.setPatientId(patientId);
        revisitNoticeParamBO.setStartTime(DateUtil.formatDate(startDate, DateUtil.DATE_TIME_FORMAT));
        revisitNoticeParamBO.setEndTime(DateUtil.formatDate(endDate, DateUtil.DATE_TIME_FORMAT));
        return emrFeignClient.checkRevisitInfo(revisitNoticeParamBO);
    }

}
