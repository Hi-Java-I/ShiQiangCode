package com.naiterui.ehp.bs.patient.controller.statistics;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.patient.service.statistics.IPatientClientStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author lx
 * @date 2022/11/5 10:04
 */
@Slf4j
@RestController
@RequestMapping("/patient/client/statistics")
public class PatientClientStatisticsController {
    @Autowired
    private IPatientClientStatisticsService patientClientStatisticsService;

    /**
     * 统计患者用户行为【患者未登录小程序】
     *
     * @param wxJsCode  微信jsCode，患者未登录小程序时，根据wxJsCode查询患者信息
     * @param eventType 事件类型：100收到离线模板消息，1001点击模板消息，1002点击IM消息，1003发送IM消息，
     *                  200收到处方模板消息，2001点击查看处方详情，2002点击购买，2003点击结算，2004点击支付
     * @return {@link Result}<{@link Void}>
     * <p>
     * <p>
     * <p>
     * 20250403 前端反馈该接口一直在报错，经排查发现云函数早就已经下架了，前端会去掉对应的调用逻辑，后端该接口废弃
     */
    @Deprecated
    @PostMapping("/record-by-js-code")
    public Result<Void> recordPatientClientBehaviourWhenPatientNotLogin(@RequestHeader("wx-js-code") String wxJsCode,
                                                                        @RequestParam("eventType") String eventType) {
        log.info("统计患者用户行为,wxJsCode={}, eventType={}", wxJsCode, eventType);
        return patientClientStatisticsService.recordPatientClientBehaviourWhenPatientNotLogin(wxJsCode, eventType);
    }

    /**
     * 20250403 前端反馈该接口一直在报错，经排查发现云函数早就已经下架了，前端会去掉对应的调用逻辑，后端该接口废弃
     */
    @Deprecated
    @PostMapping("/record")
    public Result<Void> recordPatientClientBehaviour(@RequestParam("eventType") String eventType) {
        log.info("统计患者用户行为, eventType={}", eventType);
        return patientClientStatisticsService.recordPatientClientBehaviour(eventType);
    }
}
