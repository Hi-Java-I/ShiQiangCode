package com.naiterui.ehp.bs.cms.modules.evaluation.job;

import com.naiterui.ehp.bs.cms.modules.oms.service.IEvaluationService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

@Slf4j
public class AutoEvaluationJob {

    @Resource
    private IEvaluationService evaluationService;


    /**
     * 自动审核30天内未审核评价
     * @param param
     * @return
     */
    @XxlJob(value = "AutoEvaluationJob")
    public ReturnT<String> autoEvaluation(Long param) {
        XxlJobHelper.log("传入参数param: " + param);
        //evaluationService.autoEvaluation();
        return ReturnT.SUCCESS;
    }
}
