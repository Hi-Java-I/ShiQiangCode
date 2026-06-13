package com.drstrong.health.assistant.feign.pro;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.model.trace.workOrder.BusinessEventRecordQueryRequest;
import com.drstrong.health.common.model.trace.workOrder.BusinessEventRecordVO;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.eventtrace.remote.api.BusinessEventRecordRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.record.DVALRecord;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/8/28 16:33
 */
@Component
@Slf4j
public class EventTraceFeignPlus {

    @Resource
    private BusinessEventRecordRemoteApi businessEventRecordRemoteApi;

    public List<BusinessEventRecordResponse> getBusinessEventRecordList(BusinessEventRecordListRequest listRequst){
        try {
            log.info("调用埋点接口getBusinessEventRecordList入参为：{}", JSONObject.toJSONString(listRequst));
            Result<List<BusinessEventRecordResponse>> result = businessEventRecordRemoteApi.getBusinessEventRecordListFromCk(listRequst);
            log.info("调用埋点接口getBusinessEventRecordList出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), "0")) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[埋点接口服务调用异常：getBusinessEventRecordList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<BusinessEventRecordResponse> getBusinessEventRecordByCorrelationIds(List<Long> ids,String categoryType){
        try {
            log.info("调用埋点接口getBusinessEventRecordByCorrelationIds入参为：ids={},categoryType={}", JSONObject.toJSONString(ids),categoryType);
            Result<List<BusinessEventRecordResponse>> result = businessEventRecordRemoteApi.getBusinessEventRecordByCorrelationIds(ids,categoryType);
            log.info("调用埋点接口getBusinessEventRecordByCorrelationIds出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), "0")) {
                return result.getData();
            } else {
                log.error("调用埋点接口getBusinessEventRecordByCorrelationIds业务异常result={}",result);
                throw new BusinessException("调用埋点接口getBusinessEventRecordByCorrelationIds业务异常");
            }
        } catch (Exception e) {
            log.error("[埋点接口服务调用异常：getBusinessEventRecordByCorrelationIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<BusinessEventRecordVO> getBusinessEventRecordVO(BusinessEventRecordQueryRequest query){
        try {
            log.info("调用埋点接口getBusinessEventRecordVO入参为：query:{}", JSONObject.toJSONString(query));
            Result<List<BusinessEventRecordVO>> result = businessEventRecordRemoteApi.getBusinessEventRecordVO(query);
            log.info("调用埋点接口getBusinessEventRecordVO出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), "0")) {
                return result.getData();
            } else {
                log.error("调用埋点接口getBusinessEventRecordVO业务异常result={}",result);
                throw new BusinessException("调用埋点接口getBusinessEventRecordVO业务异常");
            }
        } catch (Exception e) {
            log.error("[埋点接口服务调用异常：getBusinessEventRecordVO]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
