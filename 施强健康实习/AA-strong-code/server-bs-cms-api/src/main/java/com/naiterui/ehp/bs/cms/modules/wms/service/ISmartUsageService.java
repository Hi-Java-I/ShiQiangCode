package com.naiterui.ehp.bs.cms.modules.wms.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageExcelVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteParamVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.UsageVO;

/**
 * @author guoyongxiang
 * @date 2020/6/23 17:51
 * @since 1.0.0
 */
public interface ISmartUsageService {

    /**
     * 查询用法用量商品列表
     *
     * @param pageParamsVO
     * @param skuUsageLiteParamVO
     *
     * @return
     */
    PageVO<SkuUsageLiteVO> getList(PageParamsVO pageParamsVO, SkuUsageLiteParamVO skuUsageLiteParamVO);

    /**
     * 根据skuId获取用法用量信息
     *
     * @param skuId
     *
     * @return
     */
    SkuUsageVO getDetail(Long skuId);

    /**
     * 保存用法用量
     *
     * @param skuId
     * @param usageVO
     */
    void save(Long skuId, UsageVO usageVO) throws BusinessException;

    /**
     * 批量保存用法用量
     *
     * @param file
     */
    void upload(MultipartFile file) throws IOException, BusinessException;

    /**
     * 导出未设置用法用量的药品
     *
     * @return
     */
    List<SkuUsageExcelVO> getList4Excel();
}
