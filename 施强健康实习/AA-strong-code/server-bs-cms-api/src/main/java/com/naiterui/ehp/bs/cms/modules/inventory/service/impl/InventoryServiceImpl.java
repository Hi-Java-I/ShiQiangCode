package com.naiterui.ehp.bs.cms.modules.inventory.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.mapper.InventoryMapper;
import com.naiterui.ehp.bs.cms.modules.inventory.service.IInventoryService;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.InventoryVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuInventoryExcelVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuInventoryVO;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements IInventoryService {

    @Autowired
    private IDictService iDictService;

    @Override
    public PageVO<SkuInventoryVO> queryPage(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory) {
        QueryWrapper<SkuInventoryVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, skuInventory);

        Page<SkuInventoryVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        Map<String, List<DictVO>> dict = this.getDict(skuInventory.getType());
        page.getRecords().forEach(inventory -> {
            String skuNumber = inventory.getSkuNumber();
            //仓库Id
            Long warehouseId = inventory.getWarehouseId();
            //药品/商品属性
            List<DictVO> medicineAttributes = dict.get(String.valueOf(inventory.getMedicineAttributeId()));
            List<DictVO> commAttributes = dict.get(String.valueOf(inventory.getCommAttribute()));
            if (!CollectionUtils.isEmpty(medicineAttributes)) {
                inventory.setMedicineAttributeStr(medicineAttributes.get(0).getValue());
            } else if (!CollectionUtils.isEmpty(commAttributes)) {
                inventory.setCommAttributeStr(commAttributes.get(0).getValue());
            }

            List<InventoryVO> list = this.baseMapper.getInventoryBySku(skuNumber,warehouseId);
            list.forEach(inventoryVO -> inventoryVO.setTotalQuantity(
                    inventoryVO.getPhysicalQuantity() - inventoryVO.getWillQuantity() - inventoryVO.getTakeUpQuantity()));

            inventory.setInventors(list);

            long totalPhysicalQuantity = list.stream()
                                             .filter(inventoryVO -> inventoryVO.getStatus() == 0)
                                             .mapToLong(InventoryVO::getPhysicalQuantity)
                                             .sum();
            inventory.setTotalPhysicalQuantity(totalPhysicalQuantity);

            long totalWillQuantity = list.stream().filter(inventoryVO -> inventoryVO.getStatus() == 0).mapToLong(InventoryVO::getWillQuantity).sum();
            inventory.setTotalWillQuantity(totalWillQuantity);

            long totalTakeUpQuantity = list.stream()
                                           .filter(inventoryVO -> inventoryVO.getStatus() == 0)
                                           .mapToLong(InventoryVO::getTakeUpQuantity)
                                           .sum();
            inventory.setTotalTakeUpQuantity(totalTakeUpQuantity);


            inventory.setTotalQuantity(totalPhysicalQuantity - totalWillQuantity - totalTakeUpQuantity);
        });

        return PageVO.toPageVo(page);
    }

    @Override
    public List<Inventory> queryBySkuIdsAndWarehouseId(Set<Long> skuIds, Long warehouseId) {
        if(CollectionUtils.isEmpty(skuIds)){
           return Collections.emptyList();
        }
        LambdaQueryWrapper<Inventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Inventory::getStatus,Inventory.STATUS_NORMAL)
                .eq(Inventory::getWarehouseId,warehouseId)
                .in(Inventory::getSkuId,skuIds);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public void export(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        QueryWrapper<SkuInventoryVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, skuInventory);

        //商品库存数据
        List<SkuInventoryExcelVO> skuInventoryExcelList = this.baseMapper.getAllInventory(entityWrapper);
        //没有数据不导出
        if(CollectionUtils.isEmpty(skuInventoryExcelList)){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }

        Map<String, List<DictVO>> dict = this.getDict(skuInventory.getType());

        skuInventoryExcelList.forEach(inventory -> {
            //药品/商品属性
            List<DictVO> medicineAttributes = dict.get(String.valueOf(inventory.getMedicineAttributeId()));
            List<DictVO> commAttributes = dict.get(String.valueOf(inventory.getCommAttribute()));
            if (!CollectionUtils.isEmpty(medicineAttributes)) {
                inventory.setAttributeStr(medicineAttributes.get(0).getValue());
            } else if (!CollectionUtils.isEmpty(commAttributes)) {
                inventory.setAttributeStr(commAttributes.get(0).getValue());
            }
            //实物库存
            Long physicalQuantity = inventory.getPhysicalQuantity();
            //欲占库存数量
            Long willQuantity = inventory.getWillQuantity();
            //占用库存
            Long takeUpQuantity = inventory.getTakeUpQuantity();
            //可用库存
            inventory.setTotalQuantity(physicalQuantity - willQuantity - takeUpQuantity);
            if(inventory.getStatus() == 0){
                    inventory.setTotalPhysicalQuantity(physicalQuantity == null?0:physicalQuantity);
                    inventory.setTotalWillQuantity(willQuantity == null?0:willQuantity);
                    inventory.setTotalTakeUpQuantity(takeUpQuantity == null?0:takeUpQuantity);
            }
            inventory.setTotalQuantitys(inventory.getTotalPhysicalQuantity() - inventory.getTotalWillQuantity() - inventory.getTakeUpQuantity());
        });

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("库存", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SkuInventoryExcelVO.class).sheet("订单列表").doWrite(skuInventoryExcelList);
    }

    private QueryWrapper<SkuInventoryVO> buildEntityWrapper(PageParamsVO pageParamsVO, SkuInventoryVO skuInventory) {
        QueryWrapper<SkuInventoryVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        String type = skuInventory.getType();
        if (StringUtils.isNotBlank(type)) {
            entityWrapper.in(StringUtils.isNotBlank(type), "pp.type", type);
        }
        String skuNumber = skuInventory.getSkuNumber();
        if (StringUtils.isNotBlank(skuNumber)) {
            entityWrapper.in(StringUtils.isNotBlank(skuNumber), "ps.number", skuNumber.split("\n"));
        }
        String skuName = skuInventory.getSkuName();
        entityWrapper.like(StringUtils.isNotBlank(skuName), "ps.name", skuName);
        Integer medicineAttributeId = skuInventory.getMedicineAttributeId();
        entityWrapper.eq(medicineAttributeId != null, "pm.medicine_attribute_id", medicineAttributeId);
        Integer commAttributeId = skuInventory.getCommAttribute();
        entityWrapper.eq(commAttributeId != null, "ps.comm_attribute", commAttributeId);
        Integer agencyId = skuInventory.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }
        }
        return entityWrapper;
    }

    private Map<String, List<DictVO>> getDict(String type) {
        Map<String, List<DictVO>> listMap ;
        if ("2".equals(type)) {
            List<DictVO> commAttributesList = iDictService.queryVueList(DictContants.DICT_COMM_ATTRIBUTE);
            listMap = commAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        } else {
            List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
            listMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        }
        return listMap;
    }

}
