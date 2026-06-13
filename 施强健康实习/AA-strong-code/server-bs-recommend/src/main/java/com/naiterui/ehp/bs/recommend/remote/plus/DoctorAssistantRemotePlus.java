package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.remote.api.patientWorkOrder.PatientWorkOrderRemoteApi;
import com.drstrong.health.assistant.remote.api.work.WorkOrderCenterRemoteApi;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.remote.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description DoctorAssistantRemotePlus
 * @since 2025/5/6
 */
@Slf4j
@Component
public class DoctorAssistantRemotePlus {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Resource
    private PatientWorkOrderRemoteApi patientWorkOrderRemoteApi;

    @Resource
    private WorkOrderCenterRemoteApi workOrderCenterRemoteApi;

    /**
     * 医生待办列表(不分页)
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    public List<BacklogVO> doctorBacklogList(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("远程查询医助服务医生待办列表,queryDoctorBacklogReq:{}", JSON.toJSONString(queryDoctorBacklogReq));
        com.drstrong.health.common.model.Result<List<BacklogVO>> result = null;
        try {
            result = doctorAssistantFeignClient.doctorBacklogList(queryDoctorBacklogReq);
            if (Objects.isNull(result) || !result.isSuccess() || CollectionUtil.isEmpty(result.getData())) {
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:workOrderCenterRemoteApi-doctorBacklogList] result :{}", JSONUtil.toJsonStr(result), e);
        }
        return Lists.newArrayList();
    }

    /**
     * 医生待办列表(分页)
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    public PageResult<BacklogVO> pageQueryDoctorBacklogInfo(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("远程查询医助服务医生待办列表,queryDoctorBacklogReq:{}", JSON.toJSONString(queryDoctorBacklogReq));
        com.drstrong.health.common.model.Result<PageResult<BacklogVO>> result = null;
        try {
            result = doctorAssistantFeignClient.pageQueryDoctorBacklogInfo(queryDoctorBacklogReq);
            if (Objects.isNull(result) || !result.isSuccess() || CollectionUtil.isEmpty(result.getData().getList())) {
                return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:workOrderCenterRemoteApi-pageQueryDoctorBacklogInfo] result :{}", JSONUtil.toJsonStr(result), e);
        }
        return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
    }

    /**
     * 获取下一个待办
     *
     * @param bussinessType
     * @param previousBussinessId
     * @return
     */
    public BacklogVO getNextBackLogInfo(Integer bussinessType, Long previousBussinessId) {
        log.info("远程查询医助服务获取下一个待办,bussinessType:{},previousBussinessId:{}", bussinessType, previousBussinessId);
        com.drstrong.health.common.model.Result<BacklogVO> result = null;
        try {
            result = doctorAssistantFeignClient.getNextBackLogInfo(bussinessType, previousBussinessId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:getNextBackLogInfo] result :{}", JSONUtil.toJsonStr(result), e);
        }
        return null;
    }


    public void toArtificial(AiSceneRequest request) {
        log.info("患者转人工,request:{}", JSONUtil.toJsonStr(request));
        try {
            patientWorkOrderRemoteApi.toArtificial(request);
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:toArtificial] result :{}", JSONUtil.toJsonStr(request), e);
        }
    }

    public List<WorkOrderInfoResp> queryWorkOrderList(QueryWorkOrderListReq req) {
        log.info("DoctorAssistantRemotePlus.queryWorkOrderList:{}", JSONObject.toJSONString(req));
        try {
            return workOrderCenterRemoteApi.queryWorkOrderList(req);
        } catch (Exception e) {
            log.error("DoctorAssistantRemotePlus.queryWorkOrderList", e);
            throw new BusinessException("查询工单列表失败");
        }
    }

}
