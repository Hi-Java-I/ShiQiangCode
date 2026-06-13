package com.drstrong.health.message.fegin.impl;

import cn.hutool.http.HttpUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.message.fegin.IWorkOrderCenterClient;
import com.drstrong.health.message.tccc.enums.BusinessTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @Auther: yaofeng
 * @Date: 2024/10/14 11:28
 * @Description:
 */
@Component
@Slf4j
public class IWorkOrderCenterClientImpl implements IWorkOrderCenterClient {

    @Value("${letao.work.order.feign.client.url:}")
    private String letaoBaseUrl;

    @Override
    public WorkOrderInfoResp getById(Long id) {
        String perUrl="/workOrder/query/queryById?id="+id;
        WorkOrderInfoResp workOrderInfoResp=null;
        try {
            String s = HttpUtil.get(letaoBaseUrl+perUrl);
            workOrderInfoResp = JSONObject.parseObject(this.dealBaseResult(s, letaoBaseUrl + perUrl), WorkOrderInfoResp.class);
        }catch (Exception e){
            log.error("调用中台工单/workOrder/query/queryById 接口异常，message={}",e.getMessage());

        }
        return workOrderInfoResp;
    }

    @Override
    public List<WorkOrderInfoRespDto> getByIds(List<Long> ids) {
        String perUrl="/workOrder/query/queryByIds";
        List<WorkOrderInfoRespDto> workOrderInfoResp = new ArrayList<>();
        try {
            String param = JSON.toJSONString(ids);
            String response = HttpUtil.post(letaoBaseUrl+perUrl,param);
            workOrderInfoResp = JSONObject.parseArray(this.dealBaseResult(response, letaoBaseUrl+perUrl ), WorkOrderInfoRespDto.class);
        }catch (Exception e){
            log.error("调用中台工单/workOrder/query/queryByIds 接口异常，message={}",e.getMessage());
        }
        return workOrderInfoResp;
    }


    @Override
    public List<WorkOrderInfoResp> queryPostGreListByType(Long doctorId,Long patientId, Set<Integer> type) {
        String perUrl="/api/work-order/query/pgList";
        QueryWorkOrderListReq request = new QueryWorkOrderListReq();
        request.setUcDoctorId(doctorId);
        request.setUcPatientId(patientId);
        request.setTenantId(1);
        request.setBusinessTypes(type);
        String param = JSON.toJSONString(request);
        String response = HttpUtil.post(letaoBaseUrl + perUrl, param);
        List<WorkOrderInfoResp> workOrderInfoResp = JSON.parseArray(this.dealBaseResult(response, letaoBaseUrl + perUrl), WorkOrderInfoResp.class);
        return workOrderInfoResp;
    }

    @Override
    public List<WorkOrderInfoResp> queryPostGreList(Long doctorId, Long patientId) {
        String perUrl="/api/work-order/query/pgList";
        QueryWorkOrderListReq request = new QueryWorkOrderListReq();
        request.setUcDoctorId(doctorId);
        request.setUcPatientId(patientId);
        request.setTenantId(1);
        String param = JSON.toJSONString(request);
        String response = HttpUtil.post(letaoBaseUrl + perUrl, param);
        List<WorkOrderInfoResp> workOrderInfoResp = JSON.parseArray(this.dealBaseResult(response, letaoBaseUrl + perUrl), WorkOrderInfoResp.class);
        return workOrderInfoResp;
    }

    private String dealBaseResult(String response, String interfaceName) {
        Result result = JSON.parseObject(response, Result.class);
        if (!result.getSuccess()) {
            log.error("调用中台接口失败message={},请求参数={},入参={}", result.getMessage(), interfaceName);
            return null;
        }
        if (Objects.isNull(result.getData())){
            log.error("没有查询到相关工单信息={},工单id={}",result.getMessage(),interfaceName);
            return null;
        }
        log.info("调用中台接口={},结果集={}",interfaceName,response);
        Object data = result.getData();
       return JSON.toJSONString(data);
    }
}
