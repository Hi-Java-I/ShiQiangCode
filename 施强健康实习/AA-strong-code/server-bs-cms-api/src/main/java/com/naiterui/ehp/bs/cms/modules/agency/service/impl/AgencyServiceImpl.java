package com.naiterui.ehp.bs.cms.modules.agency.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.naiterui.ehp.bp.constants.AgencyNewContant;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.agency.constants.AgencyConstant;
import com.naiterui.ehp.bs.cms.modules.agency.mapper.AgencyMapper;
import com.naiterui.ehp.bs.cms.modules.agency.param.RelatedPharmacyParam;
import com.naiterui.ehp.bs.cms.modules.agency.service.AgencyService;
import com.naiterui.ehp.bs.cms.modules.agency.vo.AgencyPharmacyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.AgencyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.HospitalPharmacyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.PharmacySkuVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.WarehousePharmacyVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.PharmacyMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;

@Service
@DS(DsName.EHP)
public class AgencyServiceImpl implements AgencyService {

    @Autowired
    private AgencyMapper agencyMapper;
    @Autowired
    private PharmacyMapper pharmacyMapper;

    /**
     * 互联网医院基础信息返回,仅返回 id 和名称
     *
     * @author liuqiuyi
     * @date 2023/7/24 10:17
     */
    @Override
    public List<AgencyVO> agencyListQuery() {
        List<AgencyVO> agencyVOS = agencyMapper.agencyListQuery();
        agencyVOS.forEach(i->{
            i.setName(AgencyNewContant.getNameByCode(i.getId().intValue(),null));
            i.setPhysicalHospital(AgencyNewContant.getNameByCode(i.getId().intValue(),null));
        });
        return agencyVOS;
    }

    @Override
    public PageVO<AgencyVO> agencyList(PageParamsVO pageParamsVO) {
        QueryWrapper<AgencyVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        Page<AgencyVO> agencyVOPage = agencyMapper.agencyList(pageParamsVO.getPage(), entityWrapper);
        List<AgencyVO> records = agencyVOPage.getRecords();
        // 关联药店
        List<AgencyVO> agencyPharmacyList = agencyMapper.getAgencyPharmacyList();
        Map<Long, StringBuilder> relatedPharmacyMap = new HashMap<>();
        for (AgencyVO agencyVO : agencyPharmacyList) {
            Long id = agencyVO.getId();
            String name = agencyVO.getName();
            StringBuilder relatedPharmacy = relatedPharmacyMap.get(id);
            if (relatedPharmacy == null) {
                relatedPharmacy = new StringBuilder(name);
            } else {
                relatedPharmacy.append("、").append(name);
            }
            relatedPharmacyMap.put(id, relatedPharmacy);
        }
        // 备案医生数
        List<AgencyVO> recordDoctorNumList = agencyMapper.getRecordDoctorNum();
        Map<Long, Long> recordDoctorNumMap = recordDoctorNumList.stream().collect(Collectors.toMap(AgencyVO::getId, AgencyVO::getRecordDoctorNum));
        for (AgencyVO record : records) {
            Long recordDoctorNum = recordDoctorNumMap.get(record.getId());
            record.setRecordDoctorNum(recordDoctorNum == null ? 0 : recordDoctorNum);
            StringBuilder sb = relatedPharmacyMap.get(record.getId());
            if (sb != null) {
                record.setRelatedPharmacy(sb.toString());
            }
        }
        PageVO<AgencyVO> pageVO = PageVO.toPageVo(records, agencyVOPage.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
        return pageVO;
    }

    @Override
    public WarehousePharmacyVO warehousePharmacy(Long id) {
        WarehousePharmacyVO warehousePharmacyVO = new WarehousePharmacyVO();
        List<PharmacyVO> allPharmacyList = agencyMapper.getPharmacyList();
        warehousePharmacyVO.setAllPharmacyList(allPharmacyList);
        String relatedWarehouse = agencyMapper.getRelatedWarehouse(id);
        warehousePharmacyVO.setRelatedWarehouse(relatedWarehouse);
        List<PharmacyVO> relatedPharmacyList = agencyMapper.getPharmacyListByAgencyId(id);
        warehousePharmacyVO.setRelatedPharmacyList(relatedPharmacyList);
        return warehousePharmacyVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Boolean> relatedPharmacy(RelatedPharmacyParam param) {
        //参数校验
        Long id = param.getId();
        Long agencyId = agencyMapper.getAgencyById(id);
        if (agencyId == null) {
            return ResponseEntity.error("互联网医院ID错误");
        }
        List<Long> pharmacyIdList = param.getPharmacyIdList();
        List<PharmacyVO> pharmacyList = pharmacyMapper.getAllPharmacy(0);
        Map<Long, PharmacyVO> pharmacyVOMap = pharmacyList.stream().collect(Collectors.toMap(PharmacyVO::getId, t -> t));
        for (Long pharmacyId : pharmacyIdList) {
            if (pharmacyVOMap.get(pharmacyId) == null) {
                return ResponseEntity.error("待关联药店ID列表错误");
            }
        }
        // 查询当前互联网医院和三方药店关联表所有数据，
        List<AgencyPharmacyVO> agencyPharmacyVOList = agencyMapper.getPharmacyIdListByAgencyId(id);
        Map<Long, AgencyPharmacyVO> agencyPharmacyVOMap = agencyPharmacyVOList.stream().collect(Collectors.toMap(AgencyPharmacyVO::getPharmacyId, t -> t));
        // 待关联药店ID列表有 并且 状态为作废的改为正常， 待关联药店ID列表没有 并且 状态为正常的改为作废
        List<AgencyPharmacyVO> newAgencyPharmacyVOList = new ArrayList<>();
        Date nowTime = new Date();
        String userName = UserUtils.getUserName();
        for (AgencyPharmacyVO agencyPharmacyVO : agencyPharmacyVOList) {
            Long pharmacyId = agencyPharmacyVO.getPharmacyId();
            Integer invalid = agencyPharmacyVO.getInvalid();
            if (pharmacyIdList.contains(pharmacyId) && invalid == 1) {
                agencyPharmacyVO.setInvalid(0);
                agencyPharmacyVO.setChangedAt(nowTime);
                agencyPharmacyVO.setChangedBy(userName);
                newAgencyPharmacyVOList.add(agencyPharmacyVO);
            }
            if (!pharmacyIdList.contains(pharmacyId) && invalid == 0) {
                agencyPharmacyVO.setInvalid(1);
                agencyPharmacyVO.setChangedAt(nowTime);
                agencyPharmacyVO.setChangedBy(userName);
                newAgencyPharmacyVOList.add(agencyPharmacyVO);
            }
        }
        // 更新
        if (CollectionUtils.isNotEmpty(newAgencyPharmacyVOList)) {
            agencyMapper.updateAgencyPharmacyBatch(newAgencyPharmacyVOList);
        }
        // 待关联药店ID列表有 并且 互联网医院和三方药店关联表中没有的进行添加
        List<Long> addPharmacyIdList = new ArrayList<>();
        for (Long pharmacyId : pharmacyIdList) {
            if (agencyPharmacyVOMap.get(pharmacyId) == null) {
                addPharmacyIdList.add(pharmacyId);
            }
        }
        // 添加
        if (CollectionUtils.isNotEmpty(addPharmacyIdList)) {
            agencyMapper.insertAgencyPharmacyBatch(id, addPharmacyIdList, userName, nowTime);
        }
        //同步新增合作药店的合作商品
        for (Long pharmacyId : pharmacyIdList) {
            Set<Long> pharmacySkuIdSet = agencyMapper.getSkuIdListByPharmacyId(pharmacyId);
            if (CollectionUtils.isEmpty(pharmacySkuIdSet)) {
                continue;
            }
            Set<Long> agencyPharmacySkuIdSet = agencyMapper.getSkuIdListByAgencyIdAndPharmacyId(id, pharmacyId);
            pharmacySkuIdSet.removeAll(agencyPharmacySkuIdSet);
            if (CollectionUtils.isNotEmpty(pharmacySkuIdSet)) {
                agencyMapper.insertAgencyPharmacyGoodsBatch(id, pharmacyId, userName, nowTime, pharmacySkuIdSet);
            }
        }
        return ResponseEntity.ok(true);
    }

    @Override
    public PageVO<HospitalPharmacyVO> pharmacyList(PageParamsVO pageParamsVO, Long id) {
        QueryWrapper<HospitalPharmacyVO> entityWrapper = pageParamsVO.getEntityWrapper("a");
        Page<HospitalPharmacyVO> hospitalPharmacyVOPage = agencyMapper.pharmacyList(pageParamsVO.getPage(), entityWrapper, id);
        List<HospitalPharmacyVO> records = hospitalPharmacyVOPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return PageVO.toPageVo(records, hospitalPharmacyVOPage.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
        }
        List<Long> pharmacyIdList = records.stream().map(HospitalPharmacyVO::getPharmacyId).collect(Collectors.toList());
        List<HospitalPharmacyVO> onShelfList = agencyMapper.pharmacyOnShelfList(pharmacyIdList);
        Map<Long, Long> onShelfMap = onShelfList.stream().collect(Collectors.toMap(HospitalPharmacyVO::getPharmacyId, HospitalPharmacyVO::getOnShelfNum));
        List<HospitalPharmacyVO> offShelfList = agencyMapper.pharmacyOffShelfList(pharmacyIdList, id);
        Map<Long, Long> offShelfMap = offShelfList.stream().collect(Collectors.toMap(HospitalPharmacyVO::getPharmacyId, HospitalPharmacyVO::getOffShelfNum));

        for (HospitalPharmacyVO record : records) {
            Long pharmacyId = record.getPharmacyId();
            Long onShelfNum = onShelfMap.get(pharmacyId);
            record.setOnShelfNum(onShelfNum == null ? 0 : onShelfNum);
            Long offShelfNum = offShelfMap.get(pharmacyId);
            record.setOffShelfNum(offShelfNum == null ? 0 : offShelfNum);
        }
        return PageVO.toPageVo(records, hospitalPharmacyVOPage.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
    }

    @Override
    public PageVO<PharmacySkuVO> pharmacyOffGoodsList(PageParamsVO pageParamsVO, Long id, Long pharmacyId) {
        QueryWrapper<PharmacySkuVO> entityWrapper = pageParamsVO.getEntityWrapper("a");
        Page<PharmacySkuVO> pharmacySkuVOPage = agencyMapper.pharmacyOffGoodsList(pageParamsVO.getPage(), entityWrapper, id, pharmacyId);
        return PageVO.toPageVo(pharmacySkuVOPage.getRecords(), pharmacySkuVOPage.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
    }

    @Override
    public PageVO<PharmacySkuVO> pharmacyGoodsSearch(PageParamsVO pageParamsVO, Long pharmacyId, String keyword) {
        QueryWrapper<PharmacySkuVO> entityWrapper = pageParamsVO.getEntityWrapper("a");
        Page<PharmacySkuVO> pharmacySkuVOPage = agencyMapper.pharmacyGoodsSearch(pageParamsVO.getPage(), entityWrapper, pharmacyId, keyword);
        return PageVO.toPageVo(pharmacySkuVOPage.getRecords(), pharmacySkuVOPage.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pharmacyOffGoodsSave(Long agencyId, Long pharmacyId, Set<Long> skuIdList, String userName) {
        Date nowTime = new Date();
        //1. 获取原先被屏蔽的商品
        Set<Long> offSkuIdSet = agencyMapper.getPharmacyGoodsByStatus(agencyId, pharmacyId, AgencyConstant.off_status);
        //2. 取消原先sku列表的屏蔽状态
        if (CollectionUtils.isNotEmpty(offSkuIdSet)) {
        	agencyMapper.updatePharmacyGoodsBatch(agencyId, pharmacyId, offSkuIdSet, userName, nowTime, AgencyConstant.on_status);
        }
        //3. 设置当前sku列表的屏蔽状态
        if (CollectionUtils.isNotEmpty(skuIdList)) {
        	agencyMapper.updatePharmacyGoodsBatch(agencyId, pharmacyId, skuIdList, userName, nowTime, AgencyConstant.off_status);
        }
    }
    
}
