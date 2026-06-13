package com.naiterui.ehp.bs.cms.modules.inventory.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.cms.PharmacyInventoryInfoBO;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.constants.ThrowBussinessMessageContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.chinese.feign.IB2cFeignClient;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.mapper.PharmacyInventoryMapper;
import com.naiterui.ehp.bs.cms.modules.inventory.service.IPharmacyInventoryService;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.PharmacyInventoryExcelVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.PharmacyInventoryVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuPackageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @since 2023/9/5
 */
@Service
public class PharmacyInventoryServiceImpl extends ServiceImpl<PharmacyInventoryMapper, Inventory> implements IPharmacyInventoryService {

    @Autowired
    private IB2cFeignClient ib2cFeignClient;

    /**
     * 分页列表查询
     */
    @Override
    public PageVO<PharmacyInventoryVO> queryPage(PageParamsVO pageParamsVO, Long pharmacyId) throws BusinessException {
        if (pharmacyId == null) {
            throw new BusinessException(ThrowBussinessMessageContants.CHOOSE_PHARMACY);
        }
        LocalDateTime oneMonthAgoLocalDateTime = LocalDateTime.now().minusMonths(1);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String oneMonthAgoDateTime = formatter.format(Date.from(oneMonthAgoLocalDateTime.atZone(ZoneId.systemDefault()).toInstant()));
        Page<PharmacyInventoryVO> pharmacyInventoryVOPage = this.baseMapper.getNotPutStorageInventory(pageParamsVO.getPage(), pharmacyId, oneMonthAgoDateTime);
        if (Objects.isNull(pharmacyInventoryVOPage) || CollectionUtil.isEmpty(pharmacyInventoryVOPage.getRecords())) {
            return new PageVO(Lists.newArrayList(), 0L, pageParamsVO.getPageSize(), pageParamsVO.getPageNo());
        }
        List<PharmacyInventoryVO> pharmacyInventoryVOList = pharmacyInventoryVOPage.getRecords();
        Map<Integer, List<PharmacyInventoryVO>> pharmacyInventoryVOMap = pharmacyInventoryVOList.stream().collect(Collectors.groupingBy(PharmacyInventoryVO::getRecomType));

        //西药sku包含的套餐信息
        List<PharmacyInventoryVO> pharmacyInventoryVOS = pharmacyInventoryVOMap.get(PharmacyInventoryVO.RECOMTYPE_MEDICINE);
        Map<Long, SkuPackageInfo> skuPackageInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(pharmacyInventoryVOS)) {
            Set<Long> skuIds = pharmacyInventoryVOMap.get(PharmacyInventoryVO.RECOMTYPE_MEDICINE).stream().map(PharmacyInventoryVO::getSkuId).collect(Collectors.toSet());
            skuPackageInfoMap = this.baseMapper.querySkuPackageNumInfo(skuIds).stream().collect(Collectors.toMap(SkuPackageInfo::getSkuId, Function.identity(), (k1, k2) -> k1));
        }

        //健康药品sku包含的套餐信息
        List<PharmacyInventoryVO> healthPharmacyInventoryVOList = pharmacyInventoryVOMap.get(PharmacyInventoryVO.RECOMTYPE_HEALTH);
        Map<Long, SkuPackageInfo> healthSkuPackageInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(healthPharmacyInventoryVOList)) {
            Set<Long> healthSkuids = healthPharmacyInventoryVOList.stream().map(PharmacyInventoryVO::getSkuId).collect(Collectors.toSet());
            healthSkuPackageInfoMap = this.baseMapper.queryHealthSkuPackageNumInfo(healthSkuids).stream().collect(Collectors.toMap(SkuPackageInfo::getSkuId, Function.identity(), (k1, k2) -> k1));
        }

        //根据三方药品编码查询三方库存数量
        List<String> numbers = pharmacyInventoryVOList.stream().map(PharmacyInventoryVO::getNumber).distinct().collect(Collectors.toList());
        List<PharmacyInventoryInfoBO> pharmacyInventory = ib2cFeignClient.getPharmacyInventory(pharmacyId, numbers);
        if (CollectionUtil.isEmpty(pharmacyInventory)) {
            return PageVO.toPageVo(pharmacyInventoryVOPage);
        }
        Map<String, PharmacyInventoryInfoBO> pharmacyInventoryInfoBOMap = pharmacyInventory.stream().collect(Collectors.toMap(PharmacyInventoryInfoBO::getGoodsId, Function.identity(), (k1, k2) -> k1));
        for (PharmacyInventoryVO pharmacyInventoryVO : pharmacyInventoryVOPage.getRecords()) {
            if (PharmacyInventoryVO.RECOMTYPE_MEDICINE.equals(pharmacyInventoryVO.getRecomType())) {
                Integer inventory = Objects.nonNull(pharmacyInventoryInfoBOMap.get(pharmacyInventoryVO.getNumber()).getPharmacyInventory())
                        ? pharmacyInventoryInfoBOMap.get(pharmacyInventoryVO.getNumber()).getPharmacyInventory() : 0;
                if (Objects.nonNull(skuPackageInfoMap.get(pharmacyInventoryVO.getSkuId())) && inventory > 0) {
                    Integer count = skuPackageInfoMap.get(pharmacyInventoryVO.getSkuId()).getCount();
                    pharmacyInventoryVO.setPharmacyInventory(inventory / count);
                } else {
                    pharmacyInventoryVO.setPharmacyInventory(inventory);
                }
            } else if (PharmacyInventoryVO.RECOMTYPE_HEALTH.equals(pharmacyInventoryVO.getRecomType())) {
                Integer inventory = Objects.nonNull(pharmacyInventoryInfoBOMap.get(pharmacyInventoryVO.getNumber()).getPharmacyInventory())
                        ? pharmacyInventoryInfoBOMap.get(pharmacyInventoryVO.getNumber()).getPharmacyInventory() : 0;
                if (Objects.nonNull(healthSkuPackageInfoMap.get(pharmacyInventoryVO.getSkuId())) && inventory > 0) {
                    Integer count = healthSkuPackageInfoMap.get(pharmacyInventoryVO.getSkuId()).getCount();
                    pharmacyInventoryVO.setPharmacyInventory(inventory / count);
                } else {
                    pharmacyInventoryVO.setPharmacyInventory(inventory);
                }
            }
        }
        return PageVO.toPageVo(pharmacyInventoryVOPage);
    }

    /**
     * 导出
     */
    @Override
    public void export(Long pharmacyId, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        if (pharmacyId == null) {
            throw new BusinessException(ThrowBussinessMessageContants.CHOOSE_PHARMACY);
        }
        LocalDateTime oneMonthAgoLocalDateTime = LocalDateTime.now().minusMonths(1);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String oneMonthAgoDateTime = formatter.format(Date.from(oneMonthAgoLocalDateTime.atZone(ZoneId.systemDefault()).toInstant()));
        List<PharmacyInventoryExcelVO> pharmacyInventoryVOList = this.baseMapper.getNotPutStorageInventoryList(pharmacyId, oneMonthAgoDateTime);
        if (CollectionUtil.isEmpty(pharmacyInventoryVOList)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        Map<Integer, List<PharmacyInventoryExcelVO>> pharmacyInventoryVOMap = pharmacyInventoryVOList.stream().collect(Collectors.groupingBy(PharmacyInventoryExcelVO::getRecomType));

        //西药sku包含的套餐信息
        List<PharmacyInventoryExcelVO> pharmacyInventoryVOS = pharmacyInventoryVOMap.get(PharmacyInventoryVO.RECOMTYPE_MEDICINE);
        Map<Long, SkuPackageInfo> skuPackageInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(pharmacyInventoryVOS)) {
            Set<Long> skuIds = pharmacyInventoryVOMap.get(PharmacyInventoryVO.RECOMTYPE_MEDICINE).stream().map(PharmacyInventoryExcelVO::getSkuId).collect(Collectors.toSet());
            skuPackageInfoMap = this.baseMapper.querySkuPackageNumInfo(skuIds).stream().collect(Collectors.toMap(SkuPackageInfo::getSkuId, Function.identity(), (k1, k2) -> k1));
        }

        //健康药品sku包含的套餐信息
        List<PharmacyInventoryExcelVO> healthPharmacyInventoryVOList = pharmacyInventoryVOMap.get(PharmacyInventoryVO.RECOMTYPE_HEALTH);
        Map<Long, SkuPackageInfo> healthSkuPackageInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(healthPharmacyInventoryVOList)) {
            Set<Long> healthSkuids = healthPharmacyInventoryVOList.stream().map(PharmacyInventoryExcelVO::getSkuId).collect(Collectors.toSet());
            healthSkuPackageInfoMap = this.baseMapper.queryHealthSkuPackageNumInfo(healthSkuids).stream().collect(Collectors.toMap(SkuPackageInfo::getSkuId, Function.identity(), (k1, k2) -> k1));
        }

        //根据三方药品编码查询三方库存数量
        List<String> numbers = pharmacyInventoryVOList.stream().map(PharmacyInventoryExcelVO::getNumber).distinct().collect(Collectors.toList());
        List<PharmacyInventoryInfoBO> pharmacyInventory = ib2cFeignClient.getPharmacyInventory(pharmacyId, numbers);
        if (CollectionUtil.isNotEmpty(pharmacyInventory)) {
            Map<String, PharmacyInventoryInfoBO> pharmacyInventoryInfoBOMap = pharmacyInventory.stream().collect(Collectors.toMap(PharmacyInventoryInfoBO::getGoodsId, Function.identity(), (k1, k2) -> k1));
            for (PharmacyInventoryExcelVO pharmacyInventoryExcelVO : pharmacyInventoryVOList) {
                if (PharmacyInventoryVO.RECOMTYPE_MEDICINE.equals(pharmacyInventoryExcelVO.getRecomType())) {
                    Integer inventory = Objects.nonNull(pharmacyInventoryInfoBOMap.get(pharmacyInventoryExcelVO.getNumber()).getPharmacyInventory())
                            ? pharmacyInventoryInfoBOMap.get(pharmacyInventoryExcelVO.getNumber()).getPharmacyInventory() : 0;
                    if (Objects.nonNull(skuPackageInfoMap.get(pharmacyInventoryExcelVO.getSkuId())) && inventory > 0) {
                        Integer count = skuPackageInfoMap.get(pharmacyInventoryExcelVO.getSkuId()).getCount();
                        pharmacyInventoryExcelVO.setPharmacyInventory(inventory / count);
                    } else {
                        pharmacyInventoryExcelVO.setPharmacyInventory(inventory);
                    }
                } else if (PharmacyInventoryVO.RECOMTYPE_HEALTH.equals(pharmacyInventoryExcelVO.getRecomType())) {
                    Integer inventory = Objects.nonNull(pharmacyInventoryInfoBOMap.get(pharmacyInventoryExcelVO.getNumber()).getPharmacyInventory())
                            ? pharmacyInventoryInfoBOMap.get(pharmacyInventoryExcelVO.getNumber()).getPharmacyInventory() : 0;
                    if (Objects.nonNull(healthSkuPackageInfoMap.get(pharmacyInventoryExcelVO.getSkuId())) && inventory > 0) {
                        Integer count = healthSkuPackageInfoMap.get(pharmacyInventoryExcelVO.getSkuId()).getCount();
                        pharmacyInventoryExcelVO.setPharmacyInventory(inventory / count);
                    } else {
                        pharmacyInventoryExcelVO.setPharmacyInventory(inventory);
                    }
                }
            }
        }

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("三方库存", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), PharmacyInventoryExcelVO.class).sheet(fileName).doWrite(pharmacyInventoryVOList);
    }
}
