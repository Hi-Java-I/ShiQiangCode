package com.naiterui.ehp.bs.cms.modules.excel.service;

import com.naiterui.ehp.bs.cms.modules.excel.dto.ExportInfoDTO;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description: 不同业务导出策略
 * @Version: 1.0
 */
public interface ExportStrategy {

    /**
     * 执行数据查询并转换为 Excel 导出的格式
     *
     * @param request
     * @return
     */
    ExportInfoDTO executeQueryAndConvert(Object request);


}
