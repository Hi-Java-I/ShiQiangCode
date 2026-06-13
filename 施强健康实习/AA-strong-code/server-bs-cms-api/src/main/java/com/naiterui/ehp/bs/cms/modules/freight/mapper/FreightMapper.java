package com.naiterui.ehp.bs.cms.modules.freight.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.freight.bo.WarehouseIdPharmacyIdPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.AreaProvinceRelationPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.FreightPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.FreightPharmacyPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.PharmacyAreaFreightPO;
import com.naiterui.ehp.bs.cms.modules.freight.vo.FreightListVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface FreightMapper {

    /**
     * 配送费列表数据
     * @return
     */
    @Transactional(readOnly = true)
    List<FreightListVO> selectWarehousePharmacyFreightList();
    
    /**
     * 查询配送费设置界面数据
     * @param wpPO
     * @return
     */
    @Transactional(readOnly = true)
    List<FreightPO> selectFreight(@Param("wpPO") WarehouseIdPharmacyIdPO wpPO);
    
    /**
     * 保存单个药房配送费表信息
     * @param freightPharmacyPO
     */
    void savePharmacyFreight(@Param("freightPharmacyPO") FreightPharmacyPO freightPharmacyPO);

    /**
     * 查询区域对应的省份
     */
    @Transactional(readOnly = true)
    List<AreaProvinceRelationPO> selectAreaProvince();

    /**
     * 保存单个药房区域配送费表
     * @param pharmacyAreaFreightPOList
     */
    void savePharmacyAreaFreight(@Param("list") List<PharmacyAreaFreightPO> pharmacyAreaFreightPOList);

    /**
     * 删除单个药房区域配送费表
     * @param warehouseId
     * @param pharmacyId
     * @param changedBy
     */
    void deletePharmacyAreaFreight(@Param("warehouseId") Long warehouseId,@Param("pharmacyId") Long pharmacyId,@Param("changedBy") String changedBy);

    /**
     * 删除新的订单金额
     * @param changedBy
     */
    void deleteTotalOrderShippingPrice(@Param("changedBy") String changedBy);
    
    /**
     * 设置订单满多少包邮
     * @param price
     */
    void saveTotalOrderShippingPrice(@Param("price") Integer price,@Param("createdBy") String createdBy);

    /**
     * 查找订单满多少包邮
     * @return
     */
    @Transactional(readOnly = true)
    Integer selectTotalOrderShippingPrice();

    /**
     * 删除药店/药房总配送费设置
     * @param wareHouseId
     * @param pharmacyId
     */
    void deletePharmacyFreight(@Param("warehouseId") Long wareHouseId,@Param("pharmacyId") Long pharmacyId,@Param("changedBy") String changedBy);

    /**
     * 删除药店/药房区域配送费设置
     * @param wareHouseId
     * @param pharmacyId
     * @param createdBy
     */
    void deleteAreaFreight(@Param("wareHouseId") Long wareHouseId,@Param("pharmacyId") Long pharmacyId,@Param("createdBy") String createdBy);

    /**
     * 设置省市区对应关系
     * @param areaProvinceRelationList
     */
    void saveAreaProcince(@Param("list") List<AreaProvinceRelationPO> areaProvinceRelationList);
}