package com.drstrong.health.im.job;

import com.drstrong.health.im.service.IGroupService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


@Slf4j
@Component
public class PrivateGroupRemoveJob {

    @Resource
    private IGroupService groupService;


    @XxlJob("privateGroupRemoveJob")
    public ReturnT<String> privateGroupRemoveJob(String paramString) {
        paramString = paramString != null ? paramString : XxlJobHelper.getJobParam();
        Long param = null;
        if (!StringUtils.isEmpty(paramString)) {
            param = Long.valueOf(paramString);
        }
        log.info("task running privateGroupRemoveJob");
        Integer count = 0;
        try {
            count = groupService.privateGroupRemoveJob(param);
        } catch (Exception e) {
            log.info("privateGroupRemoveJob fail", e);
            return ReturnT.FAIL;
        }
        log.info("定时任务，清除私聊群BD-----------修改行数:{}", count);
        return ReturnT.SUCCESS;
    }
}
