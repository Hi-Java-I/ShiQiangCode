package com.naiterui.ehp.bs.cms.modules.freight.service.impl;

import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.freight.bo.AreaBO;
import com.naiterui.ehp.bs.cms.modules.freight.bo.AreaFreightBO;
import com.naiterui.ehp.bs.cms.modules.freight.bo.AreaFreightResultBO;
import com.naiterui.ehp.bs.cms.modules.freight.bo.WarehouseIdPharmacyIdPO;
import com.naiterui.ehp.bs.cms.modules.freight.constant.FreightConstant;
import com.naiterui.ehp.bs.cms.modules.freight.enums.AreaProvinceEnum;
import com.naiterui.ehp.bs.cms.modules.freight.mapper.FreightMapper;
import com.naiterui.ehp.bs.cms.modules.freight.po.AreaProvinceRelationPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.FreightPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.FreightPharmacyPO;
import com.naiterui.ehp.bs.cms.modules.freight.po.PharmacyAreaFreightPO;
import com.naiterui.ehp.bs.cms.modules.freight.service.FreightService;
import com.naiterui.ehp.bs.cms.modules.freight.util.Freightutils;
import com.naiterui.ehp.bs.cms.modules.freight.vo.*;
import com.naiterui.ehp.bs.cms.modules.maintain.po.CmsCityPO;
import com.naiterui.ehp.bs.cms.modules.oms.service.IOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.WarehouseAndPharmacyVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@Service
public class FreightServiceImpl implements FreightService{
    @Autowired
    private FreightMapper freightMapper;
    @Autowired
    private CityMapper cityMapper;
    @Autowired
    private IOrderService orderService;

    private static final Logger LOGGER = LoggerFactory.getLogger(FreightServiceImpl.class);
    
    @Override
    public FreightListResultVO getWarehousePharmacyFreightList() {
        FreightListResultVO freightListResultVO = new FreightListResultVO();
        Integer totalOrderShippingPrice = freightMapper.selectTotalOrderShippingPrice();
        List<FreightListVO> freightList = new ArrayList<>();
        List<FreightListVO> setUpFreightList = freightMapper.selectWarehousePharmacyFreightList();
        List<WarehouseAndPharmacyVO> warehouseAndPharmacyList = orderService.getWarehouseAndPharmacy();
        warehouseAndPharmacyList.forEach(w->{
            List<FreightListVO> collect = setUpFreightList.stream().filter(s -> s.getWpId().equals(w.getWpId()) && s.getWpType().equals(w.getWpType())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(collect)){
                collect.forEach(c->c.setDefaultFreightPrice(FreightConstant.DEFAULT_FREIGHT_PRICE));
                freightList.addAll(collect);
            }else{
                FreightListVO freightListVO = new FreightListVO();
                freightListVO.setWpId(w.getWpId());
                freightListVO.setWpName(w.getWpName());
                freightListVO.setWpType(w.getWpType());
                freightListVO.setDefaultFreightPrice(FreightConstant.DEFAULT_FREIGHT_PRICE);
                freightList.add(freightListVO);
            }
        });
        freightListResultVO.setFreightList(freightList);
        freightListResultVO.setTotalOrderShippingPrice(totalOrderShippingPrice);
        return freightListResultVO;
    }

    @Override
    public void deleteWarehousePharmacyFreight(Long wpId, Integer wpType) {
        Long wareHouseId = null;
        Long pharmacyId = null;
        if (WarehousePharmacyConstants.WAREHOUSE_TYPE.equals(wpType)) {
            wareHouseId = wpId;
        } else if (WarehousePharmacyConstants.PHARMACY_TYPE.equals(wpType)){
            pharmacyId = wpId;
        }
        String userIdStr = String.valueOf(UserUtils.getUser().getId());
        freightMapper.deletePharmacyFreight(wareHouseId, pharmacyId, userIdStr);
        freightMapper.deleteAreaFreight(wareHouseId, pharmacyId, userIdStr);
    }

    @Override
    public AreaFreightResultVO getFreight(Long wpId, Integer wpType) {
        AreaFreightResultVO areaFreightResultVO = new AreaFreightResultVO();
        List<CmsCityPO> cmsCityList = cityMapper.findCmsByType(1);
        WarehouseIdPharmacyIdPO wpPO = new WarehouseIdPharmacyIdPO();
        Freightutils.handleWarehouseIdAndPharmacyId(wpPO, wpId, wpType);
        List<FreightPO> freightList = freightMapper.selectFreight(wpPO);
        if (CollectionUtils.isNotEmpty(freightList)) {
            areaFreightResultVO.setWpId(wpId);
            areaFreightResultVO.setWpType(wpType);
            FreightPO freightPO = freightList.get(0);
            areaFreightResultVO.setFreeShippingPrice(freightPO.getFreeShippingPrice());
            Map<Long, String> cityIdNameMap = new HashMap<>();
            cmsCityList.stream().collect(Collectors.groupingBy(CmsCityPO::getId)).forEach((k, v) -> {
                cityIdNameMap.put(k, v.get(0).getName());
            });
            List<AreaFreightResultBO> areaFreight = new ArrayList<>();
            List<Long> existAreaIdList = new ArrayList();
            freightList.forEach(f -> {
                AreaFreightResultBO areaFreightBO = new AreaFreightResultBO();
                Integer areaId = f.getAreaId();
                existAreaIdList.add(Long.valueOf(areaId));
                AreaBO areaBO = new AreaBO();
                String areaName = cityIdNameMap.get(Long.valueOf(areaId));
                areaBO.setAreaId(areaId);
                areaBO.setAreaName(areaName);
                areaFreightBO.setArea(areaBO);
                areaFreightBO.setFreightPrice(f.getFreightPrice());
                areaFreight.add(areaFreightBO);
            });
            List<CmsCityPO> noExistAreaList = cmsCityList.stream().filter(c -> !existAreaIdList.contains(c.getId())).collect(Collectors.toList());
            noExistAreaList.forEach(n -> {
                AreaFreightResultBO areaFreightBO = new AreaFreightResultBO();
                AreaBO areaBO = new AreaBO();
                areaBO.setAreaId(Integer.valueOf(String.valueOf(n.getId())));
                areaBO.setAreaName(n.getName());
                areaFreightBO.setArea(areaBO);
                areaFreight.add(areaFreightBO);
            });
            areaFreight.sort(Comparator.comparing(a -> a.getArea().getAreaId()));
            areaFreightResultVO.setAreaFreight(areaFreight);
        } else {
            List<AreaFreightResultBO> areaFreight = new ArrayList<>();
            cmsCityList.forEach(c -> {
                AreaFreightResultBO areaFreightBO = new AreaFreightResultBO();
                AreaBO areaBO = new AreaBO();
                areaBO.setAreaId(Integer.valueOf(String.valueOf(c.getId())));
                areaBO.setAreaName(c.getName());
                areaFreightBO.setArea(areaBO);
                areaFreight.add(areaFreightBO);
            });
            areaFreight.sort(Comparator.comparing(a -> a.getArea().getAreaId()));
            areaFreightResultVO.setAreaFreight(areaFreight);
        }
        return areaFreightResultVO;
    }

    @Override
    public void saveFreight(AreaFreightVO areaFreightVO) throws BusinessException {
        String userIdStr = String.valueOf(UserUtils.getUser().getId());
        Integer wpType = areaFreightVO.getWpType();
        Long wpId = areaFreightVO.getWpId();
        PharmacyAreaFreightPO pharmacyAreaFreightPO = new PharmacyAreaFreightPO();
        Freightutils.handleWarehouseIdAndPharmacyId(pharmacyAreaFreightPO, wpId, wpType);
        Long warehouseId = pharmacyAreaFreightPO.getWarehouseId();
        Long pharmacyId = pharmacyAreaFreightPO.getPharmacyId();
        //设置邮费阈值
        savePharmacyFreight(areaFreightVO,warehouseId,pharmacyId,userIdStr);
        //设置区域运费
        savePharmacyAreaFreight(areaFreightVO,warehouseId,pharmacyId,userIdStr);
    }

    /**
     * 设置药店区域邮费
     * @param areaFreightVO
     * @param userIdStr
     * @throws BusinessException
     */
    private void savePharmacyAreaFreight(AreaFreightVO areaFreightVO,Long warehouseId,Long pharmacyId,String userIdStr) throws BusinessException {
        List<AreaFreightBO> areaFreightList = areaFreightVO.getAreaFreightList();
        List<Integer> areaIdList = areaFreightList.stream().map(AreaFreightBO::getAreaId).collect(Collectors.toList());
        if (areaIdList.stream().collect(Collectors.toSet()).size() != areaIdList.size()) {
            throw new BusinessException("区域不能重复设置邮费");
        }
        List<PharmacyAreaFreightPO> pharmacyAreaFreightPOList = new ArrayList<>();
        areaFreightList.forEach(a -> {
            PharmacyAreaFreightPO pharmacyAreaFreightPO = new PharmacyAreaFreightPO();
            pharmacyAreaFreightPO.setWarehouseId(warehouseId);
            pharmacyAreaFreightPO.setPharmacyId(pharmacyId);
            pharmacyAreaFreightPO.setAreaId(a.getAreaId());
            pharmacyAreaFreightPO.setFreightPrice(a.getFreightPrice());
            pharmacyAreaFreightPO.setCreatedBy(userIdStr);
            pharmacyAreaFreightPOList.add(pharmacyAreaFreightPO);
        });
        freightMapper.deletePharmacyAreaFreight(warehouseId,pharmacyId,userIdStr);
        freightMapper.savePharmacyAreaFreight(pharmacyAreaFreightPOList);
    }

    @Override
    @Cacheable(value = CacheConstants.AREA_PROVINCE)
    public List<AreaProvinceVO> getAreaProvince() {
        List<AreaProvinceVO> resultList = new ArrayList<>();
//        List<AreaProvinceRelationPO> areaProvinceRelationPOList = freightMapper.selectAreaProvince();
//        areaProvinceRelationPOList.stream().collect(Collectors.groupingBy(AreaProvinceRelationPO::getAreaName)).forEach((k,v)->{
//            AreaProvinceVO areaProvinceVO = new AreaProvinceVO();
//            areaProvinceVO.setAreaName(k);
//            List<ProvinceBO> provinceBOList = new ArrayList<>();
//            v.forEach(v1-> provinceBOList.add(new ProvinceBO(v1.getProvinceId(),v1.getProvinceName())));
//            areaProvinceVO.setProvinceList(provinceBOList);
//            resultList.add(areaProvinceVO);
//        });
        return resultList;
    }

    @Override
    public void saveTotalOrderShippingPrice(Integer price) {
        String userIdStr = String.valueOf(UserUtils.getUser().getId());
        //先删除已有的金额
        freightMapper.deleteTotalOrderShippingPrice(userIdStr);
        //保存新的金额
        freightMapper.saveTotalOrderShippingPrice(price,userIdStr);
    }

    @Override
    public void createAreaProvince() {
        List<CmsCityPO> cmsProvinceList = cityMapper.findCmsByType(1);
        Map<String,Long> provinceNameMap = new HashMap<>();
        cmsProvinceList.stream().collect(Collectors.groupingBy(CmsCityPO::getName)).forEach((k,v)->{
            provinceNameMap.put(k, v.get(0).getId());
        });
        List<AreaProvinceRelationPO> areaProvinceRelationList = new ArrayList<>();
        for(AreaProvinceEnum provinceEnum : AreaProvinceEnum.values()){
            String area = provinceEnum.getArea();
            String provinceNames = provinceEnum.getProvinceNames();
            String[] split = provinceNames.split(",");
            for (int i = 0; i < split.length; i++) {
                String provinceName = split[i];
                AreaProvinceRelationPO areaProvinceRelationPO = new AreaProvinceRelationPO();
                areaProvinceRelationPO.setAreaName(area);
                areaProvinceRelationPO.setProvinceId(provinceNameMap.get(provinceName));
                areaProvinceRelationPO.setProvinceName(provinceName);
                areaProvinceRelationList.add(areaProvinceRelationPO);
            }
        }
        freightMapper.saveAreaProcince(areaProvinceRelationList);
    }

    @Override
    public void initFreight() {
        //总订单满多少包邮
        String userIdStr = "system";
        //先删除已有的金额
//        freightMapper.deleteTotalOrderShippingPrice(userIdStr);
        //保存新的金额
//        freightMapper.saveTotalOrderShippingPrice(30000,userIdStr);
        //获取省
        List<CmsCityPO> cmsCityList = cityMapper.findCmsByType(1);
        //获取所有的三方药店和药房
        List<WarehouseAndPharmacyVO> warehouseAndPharmacyList = orderService.getWarehouseAndPharmacy();
        warehouseAndPharmacyList.forEach(w-> {
            AreaFreightVO areaFreightVO = new AreaFreightVO();
            areaFreightVO.setFreeShippingPrice(8800);
            List<AreaFreightBO> areaFreightList = new ArrayList<>();
            cmsCityList.forEach(c -> {
                AreaFreightBO areaFreightBO = new AreaFreightBO();
                areaFreightBO.setAreaId(Integer.valueOf(String.valueOf(c.getId())));
                String name = c.getName();
//                if (w.getWpName().contains("海南")) {
//                    if (name.equals("海南省")) {
//                        areaFreightBO.setFreightPrice(1200);
//                    } else {
//                        areaFreightBO.setFreightPrice(2200);
//                    }
//                } else if (w.getWpName().contains("桐庐")) {
//                    if (name.equals("江苏省") || name.equals("浙江省") || name.equals("上海市")) {
//                        areaFreightBO.setFreightPrice(1200);
//                    } else {
//                        areaFreightBO.setFreightPrice(2200);
//                    }
//                } else if (w.getWpName().contains("振康")) {
//                    areaFreightBO.setFreightPrice(ZKFreightEnum.getEnumByStatus(name));
//                }
                //浙江、江苏、上海市12元，安徽14元，其他省份/直辖市18元；
                if (w.getWpName().contains("英特")) {
                    if (name.equals("江苏省") || name.equals("浙江省") || name.equals("上海市")) {
                        areaFreightBO.setFreightPrice(1200);
                    } else if(name.equals("安徽省")){
                        areaFreightBO.setFreightPrice(1400);
                    }else{
                        areaFreightBO.setFreightPrice(1800);
                    }
                    areaFreightList.add(areaFreightBO);
                }
            });
            if(CollectionUtils.isNotEmpty(areaFreightList)){
                areaFreightVO.setAreaFreightList(areaFreightList);
                try {
                    if(w.getWpName().contains("振康") || w.getWpName().contains("英特")){
                        savePharmacyFreight(areaFreightVO,null ,w.getWpId(), userIdStr);
                        savePharmacyAreaFreight(areaFreightVO, null, w.getWpId(), userIdStr);
                    }else{
                        savePharmacyFreight(areaFreightVO, w.getWpId(), null, userIdStr);
                        savePharmacyAreaFreight(areaFreightVO, w.getWpId(), null, userIdStr);
                    }
                } catch (BusinessException e) {
                    LOGGER.info("区域重复设置运费");
                }
            }
        });
    }

    /**
     * 保存单个药房配送费表
     * @param areaFreightVO
     */
    private void savePharmacyFreight(AreaFreightVO areaFreightVO, Long warehouseId,Long pharmacyId, String userIdStr) {
        freightMapper.deletePharmacyFreight(warehouseId,pharmacyId,userIdStr);
        FreightPharmacyPO freightPharmacyPO = new FreightPharmacyPO();
        freightPharmacyPO.setWarehouseId(warehouseId);
        freightPharmacyPO.setPharmacyId(pharmacyId);
        freightPharmacyPO.setFreeShippingPrice(areaFreightVO.getFreeShippingPrice());
        freightPharmacyPO.setCreatedBy(userIdStr);
        freightMapper.savePharmacyFreight(freightPharmacyPO);
    }
    
}