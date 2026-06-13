package com.naiterui.ehp.bs.cms.modules.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.bo.b2c.cms.ProductBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Product;
import com.naiterui.ehp.bs.cms.modules.wms.entity.SkuInvoice;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductSkuVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface IProductService extends IService<Product> {

    PageVO<ProductVO> queryPage(PageParamsVO pageParamsVO, ProductVO productVO);
    
    /**
     * 导出商品列表
     * @param productVO
     */
    void export(PageParamsVO pageParamsVO, ProductVO productVO, HttpServletRequest request, HttpServletResponse response) throws IOException;

    /**
     * 保存或更新商品
     * @param productVO 商品数据
     */
    Product save(ProductVO productVO) throws BusinessException;

    /**
     * 获取商品SKU分页列表
     * @param pageParamsVO 分页参数
     * @param skuVO sku搜索参数
     */
	PageVO<ProductSkuVO> getSkuPage(PageParamsVO pageParamsVO, ProductSkuVO skuVO);

	/**
	 * SKU上架
	 * @param skuId skuID
	 */
	void skuOnline(Long skuId) throws BusinessException;

	/**
	 * SKU下架
	 * @param skuId skuID
	 */
	void skuOffline(Long skuId) throws BusinessException;
	
	/**
	 * 更新SKU销售价
	 * @param skuId skuID
	 * @param salePrice 销售价：以分为单位
	 */
	void updateSkuPrice(Long skuId, Integer salePrice) throws BusinessException;

	/**
	 * 获取sku发票信息
	 * @param skuId skuID
	 */
	SkuInvoice getSkuInvoiceInfo(Long skuId) throws BusinessException;

	/**
	 * 更新sku发票信息
	 * @param skuId skuID
	 * @param invoiceCode 发票编码
	 * @param taxRate 发票税率
	 * @return 更新后的发票信息
	 */
	SkuInvoice updateSkuInvoice(Long skuId, String invoiceCode, Integer taxRate) throws BusinessException;


	/**
	 * 查询spu
	 * @param name
	 * @param type
	 * @return
	 */
	List<ProductVO> getSpuList(String name, Integer type);


	/**
	 * spu列表
	 * @param ids
	 * @return
	 */
	List<ProductBO> getProductListByIds(Set<Long> ids);

	/**
	 * 根据编码或商品名获取商品
	 */
	PageResult<ProductVO> getSimpleProduct(String name, PageParamsVO pageParamsVO);
}
