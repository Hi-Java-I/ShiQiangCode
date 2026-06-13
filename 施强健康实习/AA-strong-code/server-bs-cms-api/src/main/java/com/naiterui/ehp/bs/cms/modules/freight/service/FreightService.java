package com.naiterui.ehp.bs.cms.modules.freight.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.freight.vo.AreaFreightResultVO;
import com.naiterui.ehp.bs.cms.modules.freight.vo.AreaFreightVO;
import com.naiterui.ehp.bs.cms.modules.freight.vo.AreaProvinceVO;
import com.naiterui.ehp.bs.cms.modules.freight.vo.FreightListResultVO;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
public interface FreightService {

    /**
     * 药房/药店配送费列表
     */
    FreightListResultVO getWarehousePharmacyFreightList();

    /**
     * 删除药店或者药房所有运费设置
     * @param wpId
     * @param wpType
     */
    void deleteWarehousePharmacyFreight(Long wpId, Integer wpType);
    
    /**
     * 获取配送费设置
     * @param wpId
     * @param wpType
     */
    AreaFreightResultVO getFreight(Long wpId, Integer wpType);
    
    /**
     * 保存区域运费
     * @param areaFreightVO
     */
    void saveFreight(AreaFreightVO areaFreightVO) throws BusinessException;

    /**
     * 获取区域对应的省份
     */
    List<AreaProvinceVO> getAreaProvince();

    /**
     * 总订单满包邮价格
     * @param price
     */
    void saveTotalOrderShippingPrice(Integer price);

    /**
     * 初始化区域对应省
     */
    void createAreaProvince();
    
    void initFreight();
}