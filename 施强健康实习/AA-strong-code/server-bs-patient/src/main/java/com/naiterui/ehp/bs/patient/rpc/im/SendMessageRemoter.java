package com.naiterui.ehp.bs.patient.rpc.im;

import java.util.Map;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.springframework.cglib.beans.BeanMap;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.bo.emr.params.SyncScaleDataBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.bo.im.PublishEduBO;
import com.naiterui.ehp.bp.bo.im.ScaleReceiptBO;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bp.utils.net.RestHttpUtil;
import com.naiterui.ehp.bs.patient.bo.CcmReportBO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.rpc.BaseRemoter;
/**
 * @Description: SendMessageRemoter
 * @Author: zhoupeipei
 * @Date： 2019/4/11 
 */
@Service
public class SendMessageRemoter extends BaseRemoter implements ISendMessageRemoter {
    private static final Logger LOGGER = LoggerFactory.getLogger(SendMessageRemoter.class);

    @Override
    public void sendScaleRemind(ScaleReceiptBO scaleBO) throws BusinessException {
        String body = JSON.toJSONString(scaleBO);
        String url = remoterConfig.getSendScaleRemindUrl();
        HttpVO httpVO = HttpClientUtil.doPost(url, body);
        if (httpVO == null || httpVO.getStatus() != HttpStatus.SC_OK) {
            LOGGER.error("给医生发送量表提醒异常, patientId:{}, doctorId:{}, scaleId:{}", scaleBO.getPatientId(), scaleBO.getDoctorId(), scaleBO.getScaleId());
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
    }

    @Override
    public void sendPublishEdu(PublishEduBO eduBO) throws BusinessException {
        String body = JSON.toJSONString(eduBO);
        String url = remoterConfig.getSendPublishEduUrl();
        HttpVO httpVO = HttpClientUtil.doPost(url, body);
        if (httpVO == null || httpVO.getStatus() != HttpStatus.SC_OK) {
            LOGGER.error("[患者扫码量表推送-金数据] ERROR ; param info : {}", eduBO.toString());
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
    }

    @Override
    public void sendEmrData(SyncScaleDataBO syncScaleDataBO) throws BusinessException {
        String body = JSON.toJSONString(syncScaleDataBO);
        String url = remoterConfig.getSyncEmrDataUrl();
        HttpVO httpVO = HttpClientUtil.doPost(url, body);
        if (httpVO == null || httpVO.getStatus() != HttpStatus.SC_OK) {
            LOGGER.error("[患者推送病历] ERROR ; param info : {}", syncScaleDataBO.toString());
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
    }

    @Override
    public void sendReport(CcmReportBO reportBO){
        String body = JSON.toJSONString(reportBO);
        Map<String, Object> paramMap = BeanMap.create(reportBO);
        String url = remoterConfig.getSendReportUrl();
        ResponseEntity<String> result = RestHttpUtil.post().url(url).paramMap(paramMap).execute(new ParameterizedTypeReference<String>() {
        });

    }
}
