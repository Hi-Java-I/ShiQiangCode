package com.naiterui.ehp.bs.cms.modules.wms.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.ehp.bp.bo.b2c.cms.CmsSkuBO;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Sku;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.SkuMapper;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuManageVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuVO;

public interface ISkuService extends IService<Sku> {
	
	SkuMapper getBaseMapper();

    SkuManageVO getSkuManage(Long productId);

    String upload(MultipartFile file) throws IOException, BusinessException;

    void updateSku(SkuVO skuVO) throws BusinessException;

    /**
     * 保存或更新sku
     * @param productId 商品ID
     * @param productName 商品名称
     * @param productNumber 商品编号
     * @param skuVO sku数据
     */
	Sku save(Long productId, String productName, String productNumber, SkuVO skuVO) throws BusinessException;

    void addErpInfo(CmsSkuBO skuVO);

    Map<Long,String> getskuNumber(Set<Long> skuIds, Integer recomType);
}
