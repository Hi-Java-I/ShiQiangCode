package com.drstrong.health.cure.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.cure.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author xialiang
 * @Description
 * @date Created in 19:51 2021/9/17
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY)
public interface TaskRemoteFeign {

    /**
     * 创建待办/日程
     * @param taskCreateEventReq
     * @return
     */
    @PostMapping("/inner/letao/api/task/create")
    Result<Long> create(@RequestBody TaskCreateEventRequest taskCreateEventReq);

    /**
     * 失效待办/日程
     * @param taskDealEventRequest
     * @return
     */
    @PostMapping({"/inner/letao/api/task/invalid"})
    Result<Boolean> invalid(@RequestBody TaskDealEventRequest taskDealEventRequest);

    /**
     * 通过BizId获取任务ID
     * @param bizId
     * @return
     */
    @PostMapping({"/inner/letao/api/task/queryTaskIdByBizId"})
    Result<Long> queryTaskIdByBizId(@RequestParam("bizId") String bizId);
}
