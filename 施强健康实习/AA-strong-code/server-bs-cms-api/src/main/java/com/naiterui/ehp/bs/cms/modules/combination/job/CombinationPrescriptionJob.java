package com.naiterui.ehp.bs.cms.modules.combination.job;

import com.naiterui.ehp.bs.cms.common.utils.QiWeiMessageUtil;
import com.naiterui.ehp.bs.cms.modules.combination.service.ICombinationPrescriptionService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/1/21 10:28
 * @ClassName: CombinationPrescriptionJob
 * @Description : 推荐方定时任务
 */
@Component
@Slf4j
public class CombinationPrescriptionJob {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private QiWeiMessageUtil qiWeiMessageUtil;

    /**
     * 修改状态 + 异常数据记录
     * @return
     */
    @XxlJob("combinationDealData")
    public ReturnT<String> combinationDealData() {
        XxlJobHelper.log("xxl-job, combinationDealData start.");
        log.info("combinationDealData---start---->推荐方状态变更+异常数据记录任务开始");
        try {
            combinationPrescriptionService.combinationDealData();
        } catch (Exception e) {
            log.error("invoke xxl-job combinationDealData 推荐方状态变更+异常数据记录任务fail !!", e);
            XxlJobHelper.log("xxl-job, combinationDealData fail !!!,errorMessage:{}", e.getMessage());
            return ReturnT.FAIL;
        }

        log.info("combinationDealData---end---->推荐方状态变更+异常数据记录任务结束");
        XxlJobHelper.log("xxl-job, combinationDealData end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 定时推送异常组合方
     * @return
     */
    @XxlJob("combinationAlertAbnormal")
    public ReturnT<String> combinationAlertAbnormal() {
        log.info("combinationAlertAbnormalJob---start---->异常推荐方预警定时任务开始");
        try {
            combinationPrescriptionService.sendQiWeiAbnormalCombinationAlert();
        } catch (Exception e) {
            log.error("combinationAlertAbnormalJob fail", e);
            qiWeiMessageUtil.sendFailAbnormalCombinationAlert();
        }
        log.info("combinationAlertAbnormalJob---end---->");
        return ReturnT.SUCCESS;
    }
}
