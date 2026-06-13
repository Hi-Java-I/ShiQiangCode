package com.drstrong.health.third.party.bigdata.utils;


import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.bigdata.properties.BigDataProperties;
import com.drstrong.health.third.party.bigdata.response.BigDataResult;
import com.drstrong.health.third.party.model.bigdata.request.ServiceDoctorRequest;
import com.drstrong.health.third.party.model.bigdata.response.DaServiceDoctorResponse;
import com.drstrong.health.third.party.model.bigdata.response.DoctorServicePatientResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/10/31
 */
@Component
@Slf4j
public class BigDataRequestUtil {

    @Resource
    private BigDataProperties bigDataProperties;

    /**
     * 调用大数据<服务医生健管UC_ID查询>API
     *
     * @param
     * @return
     */
    public BigDataResult<List<DaServiceDoctorResponse>> queryServiceDoctorAssistant(ServiceDoctorRequest request) {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, String> requestHeaderMap = new HashMap<>();
        try {
            requestHeaderMap.put("appid", bigDataProperties.getAppid());
            requestHeaderMap.put("contentType", "application/json");
            log.info("[大数据]服务医生健管UC_ID查询request, url:{}, param:{}", bigDataProperties.getServiceDoctorAssistantUrl(), JSON.toJSONString(request));
            result = HttpUtil.createPost(bigDataProperties.getServiceDoctorAssistantUrl()).addHeaders(requestHeaderMap).body(JSON.toJSONString(request)).execute().body();
            BigDataResult bigDataResult = JSON.parseObject(result, BigDataResult.class);
            bigDataResult.setClaszz(DaServiceDoctorResponse.class);
            log.info("[大数据]服务医生健管UC_ID查询response, result:{}", bigDataResult);
            return bigDataResult;
        } catch (Exception e) {
            log.error("[大数据]服务医生健管UC_ID查询", e);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }


    /**
     * 调用大数据<医生服务患者记录明细查询>API
     *
     * @param
     * @return
     */
    public BigDataResult<List<DoctorServicePatientResponse>> queryServicePatientDetail(ServiceDoctorRequest request) {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, String> requestHeaderMap = new HashMap<>();
        try {
            requestHeaderMap.put("appid", bigDataProperties.getAppid());
            requestHeaderMap.put("contentType", "application/json");
            log.info("[大数据]医生服务患者记录明细查询request, url:{}, param:{}", bigDataProperties.getServicePatientUrl(), JSON.toJSONString(request));
            result = HttpUtil.createPost(bigDataProperties.getServicePatientUrl()).addHeaders(requestHeaderMap).body(JSON.toJSONString(request)).execute().body();
            BigDataResult bigDataResult = JSON.parseObject(result, BigDataResult.class);
            bigDataResult.setClaszz(DoctorServicePatientResponse.class);
            log.info("[大数据]医生服务患者记录明细查询response, result:{}", bigDataResult);
            return bigDataResult;
        } catch (Exception e) {
            log.error("[大数据]医生服务患者记录明细查询", e);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }
}
