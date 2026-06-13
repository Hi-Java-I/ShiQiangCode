package com.naiterui.ehp.bs.cms.modules.excel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.excel.model.FileDownloadRecords;

import java.util.Set;

/**
 * @Author: liuyi
 * @CreateTime: 2024-08-30
 * @Description:
 * @Version: 1.0
 */
@DS(DsName.CMS)
public interface ExcelMapper extends BaseMapper<FileDownloadRecords> {
    void updateStatusByIds(Set<Long> ids);
}
