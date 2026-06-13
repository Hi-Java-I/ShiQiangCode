package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.RecomAuditConfig;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.RecomAuditConfigVO;

/**
 * @author guoyongxiang
 * @date 2019-06-20 13:46
 * @since 1.0.0
 */
public interface IMedictionRecomAuditService extends IService<RecomAuditConfig> {

    /**
     * 分页查询审核开关操作记录
     *
     * @param pageParamsVO
     *
     * @return
     */
    PageVO<RecomAuditConfigVO> queryPage(PageParamsVO pageParamsVO);

}
