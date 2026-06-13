package com.naiterui.ehp.bs.cms.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Log;

/**
 * 系统日志
 */
public interface ILogService extends IService<Log> {

    PageVO<Log> queryPage(PageParamsVO pageParamsVO, Log log);

    void saveLog(Log entity);

}
