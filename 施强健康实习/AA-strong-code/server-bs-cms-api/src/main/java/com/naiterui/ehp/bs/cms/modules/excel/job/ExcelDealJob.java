package com.naiterui.ehp.bs.cms.modules.excel.job;

import com.naiterui.ehp.bs.cms.modules.excel.service.IExcelService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author yliu
 */
@Component
@Slf4j
public class ExcelDealJob {


    @Resource
    private IExcelService excelService;

    /**
     * 定期删除表格
     *
     * @return
     */
    @XxlJob("deleteExcelTask")
    public ReturnT<String> deleteExcelTask() {
        XxlJobHelper.log("xxl-job, deleteExcelTask start.");
        log.info("deleteExcelTask---start---->删除过期excel任务开始");
        try {
            excelService.deleteExcel();
        } catch (Exception e) {
            log.error("invoke xxljob deleteExcelTask 删除过期excel任务fail !!", e);
            XxlJobHelper.log("xxl-job, deleteExcelTask fail !!!,erorrMessage:{}", e.getMessage());
        }

        log.info("deleteExcelTask---end---->删除过期excel任务结束");
        XxlJobHelper.log("xxl-job, deleteExcelTask end.");
        return ReturnT.SUCCESS;
    }
}
