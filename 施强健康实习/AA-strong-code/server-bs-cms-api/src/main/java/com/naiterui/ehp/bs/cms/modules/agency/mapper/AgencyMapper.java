package com.naiterui.ehp.bs.cms.modules.agency.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.agency.vo.*;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;

@DS(DsName.EHP)
public interface AgencyMapper extends BaseMapper<RecordAgency> {

    @Transactional(readOnly = true)
    List<AgencyVO> agencyListQuery();

    @Transactional(readOnly = true)
    Page<AgencyVO> agencyList(@Param("page") IPage<Object> page,@Param("ew") QueryWrapper<AgencyVO> entityWrapper);

    @Transactional(readOnly = true)
    List<AgencyVO> getRecordDoctorNum();

    @Transactional(readOnly = true)
    List<PharmacyVO> getPharmacyList();

    @Transactional(readOnly = true)
    String getRelatedWarehouse(@Param("id") Long id);

    @Transactional(readOnly = true)
    List<PharmacyVO> getPharmacyListByAgencyId(@Param("id") Long id);

    @Transactional(readOnly = true)
    List<AgencyVO> getAgencyPharmacyList();

    @Transactional(readOnly = true)
    Long getAgencyById(@Param("id") Long id);

    @Transactional(readOnly = true)
    List<AgencyPharmacyVO> getPharmacyIdListByAgencyId(@Param("id") Long id);

    void updateAgencyPharmacyBatch(@Param("list") List<AgencyPharmacyVO> agencyPharmacyVOList);

    void insertAgencyPharmacyBatch(@Param("agencyId") Long agencyId, @Param("pharmacyIdList") List<Long> pharmacyIdList,
                                   @Param("userName") String userName, @Param("nowTime") Date nowTime);

    void insertAgencyPharmacyGoodsBatch(@Param("agencyId") Long agencyId, @Param("pharmacyId") Long pharmacyId,
                                   @Param("userName") String userName, @Param("nowTime") Date nowTime, @Param("skuIdList") Set<Long> skuIdList);

    @Transactional(readOnly = true)
    Page<HospitalPharmacyVO> pharmacyList(@Param("page") IPage<Object> page,
                                          @Param("ew") QueryWrapper<HospitalPharmacyVO> entityWrapper, @Param("id") Long id);

    @Transactional(readOnly = true)
    List<HospitalPharmacyVO> pharmacyOnShelfList(@Param("pharmacyIdList") List<Long> pharmacyIdList);

    @Transactional(readOnly = true)
    List<HospitalPharmacyVO> pharmacyOffShelfList(@Param("pharmacyIdList") List<Long> pharmacyIdList, @Param("id") Long id);

    @Transactional(readOnly = true)
    Page<PharmacySkuVO> pharmacyOffGoodsList(@Param("page") IPage<Object> page, @Param("ew") QueryWrapper<PharmacySkuVO> entityWrapper,
                                             @Param("id") Long id, @Param("pharmacyId") Long pharmacyId);

    @Transactional(readOnly = true)
    Page<PharmacySkuVO> pharmacyGoodsSearch(@Param("page") IPage<Object> page, @Param("ew") QueryWrapper<PharmacySkuVO> entityWrapper,
                                             @Param("pharmacyId") Long pharmacyId, @Param("keyword") String keyword);

    @Transactional(readOnly = true)
    Set<Long> getPharmacyGoodsByStatus(@Param("id") Long id, @Param("pharmacyId") Long pharmacyId, @Param("status") Integer status);

    void updatePharmacyGoodsBatch(@Param("id") Long id, @Param("pharmacyId") Long pharmacyId, @Param("skuIdList") Set<Long> updateSkuIdList,
                                  @Param("userName") String userName, @Param("nowTime") Date nowTime, @Param("status") Integer status);

    @Transactional(readOnly = true)
    Set<Long> getSkuIdListByPharmacyId(@Param("pharmacyId") Long pharmacyId);

    @Transactional(readOnly = true)
    Set<Long> getSkuIdListByAgencyIdAndPharmacyId(@Param("id") Long id, @Param("pharmacyId") Long pharmacyId);

}
