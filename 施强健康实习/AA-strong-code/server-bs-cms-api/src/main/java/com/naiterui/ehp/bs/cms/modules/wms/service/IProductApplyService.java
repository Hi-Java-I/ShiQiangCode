package com.naiterui.ehp.bs.cms.modules.wms.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductApply;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductApplyLog;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductApplyVO;

/**
 * 商品信息申请服务
 */
public interface IProductApplyService extends IService<ProductApply> {

    PageVO<ProductApplyVO> getPage(PageParamsVO pageParamsVO, ProductApplyVO vo);
    
    /**
     * 获取商品申请详情
     * @param applyId 商品申请ID
     */
    ProductApplyVO getDetail(Long applyId) throws BusinessException;
    
    /**
     * 获取商品申请操作日志分页列表
     * @param applyId 商品申请ID
     */
    PageVO<ProductApplyLog> getLogPage(PageParamsVO pageParamsVO, Long applyId);
    
    /**
     * 保存或更新商品申请
     * @param vo 商品申请数据
     * @param saveLog 是否保存操作日志
     */
    ProductApply save(ProductApplyVO vo, boolean saveLog) throws BusinessException;

    /**
     * 提交申请
     * @param vo 商品申请数据
     */
	ProductApplyVO submit(ProductApplyVO vo) throws BusinessException;

	/**
	 * 审核
	 * @param applyId 申请ID
	 * @param pass 是否通过：0-不通过，1-通过
	 * @param checkRemark 审核备注
	 */
	void check(Long applyId, Integer pass, String checkRemark) throws BusinessException;

	/**
	 * 同步商品申请数据至商品和sku
	 * @param applyId 申请ID
	 */
	ProductApply sync(Long applyId) throws BusinessException;

	/**
     * 获取内部药房选项列表
     */
    List<Map<String, Object>> getWarehouseOptions();
    
}
