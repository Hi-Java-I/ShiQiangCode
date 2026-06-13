package com.naiterui.ehp.bs.cms.modules.inventory.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.PharmacyInventoryExcelVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.PharmacyInventoryVO;
import com.naiterui.ehp.bs.cms.modules.inventory.vo.SkuPackageInfo;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @since 2023/9/5
 */
@DS(DsName.EHP)
public interface PharmacyInventoryMapper extends BaseMapper<Inventory> {

    @Transactional(readOnly = true)
    Page<PharmacyInventoryVO> getNotPutStorageInventory(@Param("page") IPage<Object> page, @Param("pharmacyId") Long pharmacyId, @Param("time") String time);

    @Transactional(readOnly = true)
    List<PharmacyInventoryExcelVO> getNotPutStorageInventoryList(@Param("pharmacyId") Long pharmacyId, @Param("time") String time);

    @Transactional(readOnly = true)
    List<SkuPackageInfo> querySkuPackageNumInfo(@Param("skuIds") Set<Long> skuIds);

    @Transactional(readOnly = true)
    List<SkuPackageInfo> queryHealthSkuPackageNumInfo(@Param("skuIds") Set<Long> skuIds);
}
