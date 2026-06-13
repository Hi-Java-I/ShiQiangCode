package com.drstrong.health.im.remote;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.remote.api.work.WorkOrderCenterRemoteApi;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.im.feign.DoctorAssistantFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024/07/15
 */
@Slf4j
@Component
public class DoctorAssistantRemotePlus {

    @Resource
    private WorkOrderCenterRemoteApi workOrderCenterRemoteApi;

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    public List<WorkOrderInfoResp> queryWorkOrderList(QueryWorkOrderListReq request) {
        log.info("远程查询医助服务工单列表,param:{}", JSONUtil.toJsonStr(request));
        try {
            request.setTenantId(DockingConstant.TENANT_ID);
            List<WorkOrderInfoResp> result = workOrderCenterRemoteApi.queryWorkOrderList(request);
            if (CollUtil.isNotEmpty(result)) {
                return result;
            }
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:workOrderCenterRemoteApi-queryWorkOrderList] request :{}", JSONUtil.toJsonStr(request), e);
            throw new BusinessException(e.getMessage());
        }
        return Collections.emptyList();
    }

    public List<BacklogVO> doctorBacklogList(Integer backlogStatus,
                                             Long ucUserId,
                                             List<Integer> backlogBusinessTypeList) {
        log.info("远程查询医助服务医生待办列表,backlogStatus:{},ucUserId:{},backlogBusinessTypeList:{}", backlogStatus, ucUserId, backlogBusinessTypeList);
        com.drstrong.health.common.model.Result<List<BacklogVO>> result = null;
        try {
            QueryDoctorBacklogReq queryDoctorBacklogReq = QueryDoctorBacklogReq.builder()
                    .backlogStatus(backlogStatus)
                    .doctorUcId(ucUserId)
                    .backlogBusinessTypeList(backlogBusinessTypeList)
                    .sortType(QueryDoctorBacklogReq.SORTBY_CREATETIME_DESC)
                    .build();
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

}
