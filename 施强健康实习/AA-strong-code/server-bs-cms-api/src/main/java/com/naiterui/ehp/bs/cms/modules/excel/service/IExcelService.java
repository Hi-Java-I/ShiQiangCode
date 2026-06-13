package com.naiterui.ehp.bs.cms.modules.excel.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.ExportTaskMqMsg;
import com.naiterui.ehp.bs.cms.modules.excel.vo.ExportTaskVO;
import com.naiterui.ehp.bs.cms.modules.excel.vo.AsyncExcelInfoVO;
import com.naiterui.ehp.bs.cms.modules.excel.vo.AsyncExcelQueryVO;

/**
 * @Author: liuyi
 * @CreateTime: 2024-08-30
 * @Description: 异步导出excel
 * @Version: 1.0
 */
public interface IExcelService {

    PageResult<AsyncExcelInfoVO> getExcelTaskList(AsyncExcelQueryVO asyncExcelQueryVO);

    void submitAsyncExcelTask(ExportTaskVO exportTask);

    void executeExportTask(ExportTaskMqMsg exportTaskMqMsg);

    void deleteExcel();

}
