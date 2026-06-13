package com.drstrong.health.cure.controller.api;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.service.ICureReConsultRemindService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@Api(tags = "复诊提醒内部接口")
@RequestMapping("/cure/re-consult-remind")
public class ReConsultRemindApi {
    @Autowired
    ICureReConsultRemindService iCureReConsultRemindService;

    /**
     * 物流订单签收“回调”，为处方创建定时任务发送复诊提醒
     * 假回调，而是轮询（一个小时查询一次）
     *
     * @param orderId 订单id
     * @param recomId 处方id
     * @param recomType 处方类型
     * @return {@link CommonResponse<Void>}
     * @author lx
     * @date 2021/12/10 16:14
     */
    @PostMapping("/logistics/receive")
    @ApiOperation(value = "物流订单签收回调", httpMethod = "POST")
    public CommonResponse<Void> createTaskForSignedOrder(@RequestParam(value = "orderId") Long orderId,
                                                         @RequestParam(value = "recomId") Long recomId,
                                                         @RequestParam(value = "recomType",required = false) Integer recomType) {
        return iCureReConsultRemindService.createTaskForSignedOrder(orderId, recomId, recomType);
    }

    /**
     * 复诊提醒定时任务回调,给患者发送复诊提醒
     *
     * @param reConsultRemindId
     * @return {@link CommonResponse<Void>}
     * @author lx
     * @date 2021/12/10 16:22
     */
    @PostMapping("/send-msg/schedule/callback")
    @ApiOperation(value = "复诊提醒定时任务回调", httpMethod = "POST")
    public CommonResponse<Void> handleReConsultRemindCallback(@RequestParam(value = "reConsultRemindId",required = false) Long reConsultRemindId) {
        return iCureReConsultRemindService.handleReConsultRemindCallback(reConsultRemindId);
    }

    /**
     * 根据随访量表发送id获取复诊提醒内容
     *
     * @param surveySendId
     * @return {@link  String}
     * @author lx
     * @date 2021/12/27 13:50
     */
    @GetMapping("/inner/get-remind-content")
    @ApiOperation(value = "根据随访量表发送id获取复诊提醒内容", httpMethod = "GET")
    public String getRemindContentBySurveySendId(@RequestParam(value = "surveySendId") Long surveySendId) {
        return iCureReConsultRemindService.getRemindContentBySurveySendId(surveySendId);
    }

    /**
     * 建议处方是否已经设置复诊提醒
     * @param recomId
     * @return
     */
    @GetMapping("/checkExist")
    @ApiOperation(value = "建议处方是否已经设置复诊提醒", httpMethod = "GET")
    CommonResponse<Integer> checkExist(@RequestParam("recomId") Long recomId){
        return iCureReConsultRemindService.checkExist(recomId);
    }

}
