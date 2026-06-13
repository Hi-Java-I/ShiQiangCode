package com.naiterui.ehp.bs.recommend.service.job;

import cn.hutool.core.date.DateUtil;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionEffectivenessExtraService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

@Component
@Slf4j
public class PrescriptionEffectivenessExtraJob {

    @Resource
    private IPrescriptionEffectivenessExtraService prescriptionEffectivenessExtraService;

    @XxlJob("dealCompensationData")
    public ReturnT<String> dealCompensationData() {
        XxlJobHelper.log("xxl-job, dealCompensationData start.");
        log.info("start running dealCompensationData task");
        // 获取前一天的开始时间
        Date startOfYesterday = DateUtil.beginOfDay(DateUtil.yesterday());
        // 获取前一天的结束时间
        Date endOfYesterday = DateUtil.endOfDay(DateUtil.yesterday());

        prescriptionEffectivenessExtraService.dealCompensationData(IPrescriptionEffectivenessExtraService.DEFAULT_BATCH_SIZE, startOfYesterday, endOfYesterday);

        log.info("end running dealCompensationData task");
        XxlJobHelper.log("xxl-job, dealCompensationData end.");
        return ReturnT.SUCCESS;
    }
}
