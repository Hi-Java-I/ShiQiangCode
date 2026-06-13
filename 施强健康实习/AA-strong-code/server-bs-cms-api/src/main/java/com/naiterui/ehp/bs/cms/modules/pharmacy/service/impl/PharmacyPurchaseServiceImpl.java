package com.naiterui.ehp.bs.cms.modules.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.DepositPurchase;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.DepositPurchaseMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyPurchaseService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.DeliveryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.InventoryVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacySelectVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PurchaseVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class PharmacyPurchaseServiceImpl extends ServiceImpl<DepositPurchaseMapper, DepositPurchase> implements IPharmacyPurchaseService {

    @Override
    public PageVO<PurchaseVO> purchaseList(PageParamsVO pageParamsVO, PurchaseVO purchaseVO) {
        handleMonthType(pageParamsVO);
        QueryWrapper<PurchaseVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, purchaseVO);
        Page<PurchaseVO> page = this.baseMapper.purchaseList(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    private void handleMonthType(PageParamsVO pageParamsVO) {
        if((EmployOperDailyVO.MONTH_TYPE.equals(pageParamsVO.getDateType()) || EmployOperDailyVO.MONTH_TYPE_INTEGER.equals(pageParamsVO.getDateType()))
                && StringUtils.isNotBlank(pageParamsVO.getDateLte())){
            String addOneDayDateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToMonthDate(pageParamsVO.getDateLte()),
                    1, ChronoUnit.MONTHS),DateUtils.YEAR_MONTH_FORMAT);
            pageParamsVO.setDateLte(addOneDayDateLte);
        }
    }

    @Override
    public List<PharmacySelectVO> pharmacyList() {
        return baseMapper.pharmacyList();
    }

    private QueryWrapper<PurchaseVO> buildEntityWrapper(PageParamsVO pageParamsVO, PurchaseVO purchaseVO) {
        QueryWrapper<PurchaseVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        entityWrapper.eq("t.pharmacy_id", purchaseVO.getPharmacyId());
        List<Integer> orderStatusList = new ArrayList<>();
        orderStatusList.add(5);
        orderStatusList.add(6);
        orderStatusList.add(7);
        entityWrapper.in("t.order_status", orderStatusList);
        return entityWrapper;
    }

    @Override
    public PageVO<DeliveryVO> deliveryList(PageParamsVO pageParamsVO, DeliveryVO deliveryVO) {
        handleMonthType(pageParamsVO);
        QueryWrapper<DeliveryVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, deliveryVO);
        Page<DeliveryVO> page = this.baseMapper.deliveryList(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    private QueryWrapper<DeliveryVO> buildEntityWrapper(PageParamsVO pageParamsVO, DeliveryVO deliveryVO) {
        QueryWrapper<DeliveryVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        entityWrapper.eq("t.pharmacy_id", deliveryVO.getPharmacyId());
        List<Integer> orderStatusList = new ArrayList<>();
        orderStatusList.add(5);
        orderStatusList.add(6);
        orderStatusList.add(7);
        entityWrapper.in("t.order_status", orderStatusList);
        return entityWrapper;
    }

    @Override
    public PageVO<InventoryVO> inventoryList(PageParamsVO pageParamsVO, InventoryVO inventoryVO) {
        handleMonthType(pageParamsVO);
        QueryWrapper<InventoryVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, inventoryVO);
        Page<InventoryVO> page = this.baseMapper.inventoryList(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    private QueryWrapper<InventoryVO> buildEntityWrapper(PageParamsVO pageParamsVO, InventoryVO inventoryVO) {
        QueryWrapper<InventoryVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        entityWrapper.eq("t.pharmacy_id", inventoryVO.getPharmacyId());
        List<Integer> orderStatusList = new ArrayList<>();
        orderStatusList.add(5);
        orderStatusList.add(6);
        orderStatusList.add(7);
        entityWrapper.in("t.order_status", orderStatusList);
        return entityWrapper;
    }
}
