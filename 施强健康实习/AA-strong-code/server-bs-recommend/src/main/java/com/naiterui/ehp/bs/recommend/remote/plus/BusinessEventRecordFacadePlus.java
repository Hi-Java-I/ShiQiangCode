package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordUpdateRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.eventtrace.remote.api.BusinessEventRecordRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/11 16:32
 */
@Component
@Slf4j
public class BusinessEventRecordFacadePlus {

    @Resource
    private BusinessEventRecordRemoteApi businessEventRecordRemoteApi;

    public List<BusinessEventRecordResponse> getBusinessEventRecordList(BusinessEventRecordListRequest listRequest) {
        try {
            Result<List<BusinessEventRecordResponse>> result = businessEventRecordRemoteApi.getBusinessEventRecordList(listRequest);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("获取业务事件记录列表，listRequest：{}，result：{}", listRequest, result);
            }
        } catch (Exception e) {
            log.error("获取业务事件记录列表", e);
        }
        return Lists.newArrayList();
    }

    public List<BusinessEventRecordResponse> getBusinessEventRecordListFromCk(BusinessEventRecordListRequest listRequest) {
        log.info("查询ck埋点数据参数,param:{}", JSONUtil.toJsonStr(listRequest));
        try {
            Result<List<BusinessEventRecordResponse>> result = businessEventRecordRemoteApi.getBusinessEventRecordListFromCk(listRequest);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("获取业务事件记录列表，listRequest：{}，result：{}", listRequest, result);
            }
        } catch (Exception e) {
            log.error("获取业务事件记录列表", e);
        }
        return Lists.newArrayList();
    }

    public Boolean preSaveBusinessEventRecord(BusinessEventRecordAddRequest request) {
        try {
            Result<Boolean> result = businessEventRecordRemoteApi.preSaveBusinessEventRecord(request);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("上传埋点 request：{}，result：{}", request, result);
            }
        } catch (Exception e) {
            log.error("上传埋点失败", e);
        }
        return Boolean.FALSE;
    }

    public BusinessEventRecordResponse updateBusinessEventRecord(BusinessEventRecordUpdateRequest request) {
        try {
            Result<BusinessEventRecordResponse> result = businessEventRecordRemoteApi.updateBusinessEventRecord(request);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("修改业务事件记录列表，request：{}，result：{}", request, result);
            }
        } catch (Exception e) {
            log.error("修改业务事件记录列表", e);
        }
        return null;
    }
}
