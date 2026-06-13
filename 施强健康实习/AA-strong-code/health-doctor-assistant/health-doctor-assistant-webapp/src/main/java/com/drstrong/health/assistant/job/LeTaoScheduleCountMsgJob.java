package com.drstrong.health.assistant.job;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.bo.AddUserUnReadRequestBO;
import com.drstrong.health.assistant.bo.LeTaoScheduleCountBO;
import com.drstrong.health.assistant.feign.ILeTaoMsgCenterFeignClient;
import com.drstrong.health.assistant.service.IAdScheduleThemeService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

@Slf4j
public class LeTaoScheduleCountMsgJob {

    @Autowired
    private IAdScheduleThemeService scheduleThemeService;

    @Autowired
    private ILeTaoMsgCenterFeignClient leTaoMsgCenterFeignClient;

    @XxlJob("startLeTaoScheduleCountMsgJob")
    public ReturnT<String> startReminderCreateEventJob(String param) {
        XxlJobHelper.log("xxl-job, startLeTaoScheduleCountMsgJob start.");
        startLeTaoScheduleCountMsgHandler();
        XxlJobHelper.log("xxl-job, startLeTaoScheduleCountMsgJob end.");
        return ReturnT.SUCCESS;
    }

    private void startLeTaoScheduleCountMsgHandler() {
        try {
            List<LeTaoScheduleCountBO> list = scheduleThemeService.bdScheduleCountWithDate(LocalDate.now());
            if (CollectionUtils.isNotEmpty(list)) {
                AddUserUnReadRequestBO requestBO = new AddUserUnReadRequestBO(list);
                log.info("未读日程通知中台消息中心请求入参, request:{}", JSONObject.toJSON(requestBO));
                JSONObject jsonObject = leTaoMsgCenterFeignClient.addUserDayUnRead(requestBO);
                log.info("未读日程通知中台消息中心请求结果, result:{}", jsonObject);
            }
        } catch (Exception e) {
            log.error("startLeTaoScheduleCountMsgJob fail", e);
        }
    }
}
