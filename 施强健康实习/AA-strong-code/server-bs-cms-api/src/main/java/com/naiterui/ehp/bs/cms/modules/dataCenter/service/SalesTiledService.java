package com.naiterui.ehp.bs.cms.modules.dataCenter.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.query.SalesTiledQuery;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.SalesTiledVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Auther: lw
 * @Date: 2021/1/20
 * @Description:
 */
public interface SalesTiledService {
    /**
     * 客户销售数据平铺展示
     * @param query
     */
    PageVO<SalesTiledVO> getList(SalesTiledQuery query) throws BusinessException;
    
    /**
     * 导出销售数据平铺
     * @param query
     */
    void export(SalesTiledQuery query, HttpServletResponse response) throws IOException, BusinessException;
}
