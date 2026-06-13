package com.naiterui.ehp.bs.cms.modules.pharmacy.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.DepositPurchase;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.DeliveryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.InventoryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacySelectVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PurchaseVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface DepositPurchaseMapper extends BaseMapper<DepositPurchase> {
    @Transactional(readOnly = true)
    List<PharmacySelectVO> pharmacyList();

    @Transactional(readOnly = true)
    Page<PurchaseVO> purchaseList(@Param("page") IPage<PurchaseVO> page, @Param("ew") QueryWrapper<PurchaseVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<DeliveryVO> deliveryList(@Param("page") IPage<DeliveryVO> page, @Param("ew") QueryWrapper<DeliveryVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<InventoryVO> inventoryList(@Param("page") IPage<InventoryVO> page, @Param("ew") QueryWrapper<InventoryVO> entityWrapper);
}
