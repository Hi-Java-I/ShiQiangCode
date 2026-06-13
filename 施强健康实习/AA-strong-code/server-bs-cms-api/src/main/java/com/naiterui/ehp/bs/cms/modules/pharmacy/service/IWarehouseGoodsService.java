package com.naiterui.ehp.bs.cms.modules.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.WarehouseGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseGoodsVO;

public interface IWarehouseGoodsService extends IService<WarehouseGoods> {

    PageVO<WarehouseGoodsVO> queryPage(PageParamsVO pageParamsVO, WarehouseGoodsVO warehouseGoodsVO);

    PageVO<WarehouseGoodsVO> selectList(PageParamsVO pageParamsVO, Long warehouseId);

}
