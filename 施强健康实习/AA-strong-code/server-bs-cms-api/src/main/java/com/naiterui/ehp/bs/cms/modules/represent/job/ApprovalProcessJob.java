package com.naiterui.ehp.bs.cms.modules.represent.job;


import cn.hutool.json.JSONObject;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.query.OaWorkflowStatusQueryEventReq;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.active.dto.PlatformDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IAssistantFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.ILetaoFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.ApprovalProcessMapper;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ApprovalStatusVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.NoticeVO;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 定时同步 流程
 */
@Slf4j
@Component
public class ApprovalProcessJob {

    @Autowired
    private ILetaoFeignClient letaoFeignClient;

    @Autowired
    private ApprovalProcessMapper approvalProcessMapper;

    @Autowired
    private IAssistantFeignClient assistantFeignClient;

    @XxlJob(value = "updateApprovalProcess")
    public ReturnT<String> updateApprovalProcess() throws BusinessException {
        //获取 审批中的流程状态
        Set<Long> approvalStatus = approvalProcessMapper.selectApprovalProcessStatus();
        if (!CollectionUtils.isEmpty(approvalStatus)) {
            OaWorkflowStatusQueryEventReq oaWorkflowStatusQueryEventReq = new OaWorkflowStatusQueryEventReq();
            oaWorkflowStatusQueryEventReq.setEventName("oaWorkflowStatusQueryEvent");
            oaWorkflowStatusQueryEventReq.setWorkflowIds(approvalStatus);
            // 获取审批 流程 ID 和状态
            Result<Map<Long, Integer>> mapResult = letaoFeignClient.postWorkOrderEvent(oaWorkflowStatusQueryEventReq);
            log.info("获取中台审批数据:{}",mapResult);
            if (Boolean.TRUE.equals(mapResult.getSuccess())) {
                //转换map
                Map<Long, Integer> data = mapResult.getData();
                if (CollectionUtils.isEmpty(data)) {
                    return ReturnT.SUCCESS;
                }
                //转换格式方便sql 修改
                Set<Long> set = data.keySet();
                for (Long approvalId : set) {
                    if (data.get(approvalId) != 0) {
                        //流程主表id
                        String id=approvalProcessMapper.getIdByWorkflowId(approvalId);
                        NoticeVO noticeVO = new NoticeVO();
                        noticeVO.setBusinessId(id);
                        noticeVO.setSuccessFlag(data.get(approvalId));
                        assistantFeignClient.approveCallback(noticeVO);
                    }
                }
            }
        }


        return ReturnT.SUCCESS;
    }
}
