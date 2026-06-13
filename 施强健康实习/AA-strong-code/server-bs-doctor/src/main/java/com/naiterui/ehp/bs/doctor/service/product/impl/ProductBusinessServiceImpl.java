package com.naiterui.ehp.bs.doctor.service.product.impl;

import cn.hutool.json.JSONUtil;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.bo.doctor.product.CheckSkuProhibitAreaRequest;
import com.naiterui.ehp.bs.doctor.fegin.IB2cFeignClient;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.product.ProductBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/4/25 11:59
 */
@Slf4j
@Service
public class ProductBusinessServiceImpl implements ProductBusinessService {
    @Resource
    IB2cFeignClient b2cFeignClient;

    @Resource
    IDoctorService doctorService;

    @Override
    public Set<Long> checkSkuProhibitAreaByDoctorId(Long doctorId, Long ucDoctorId, Set<Long> skuIds) {
        // 1、获取医生所属医院的区域信息
        DoctorCityInfo doctorCityInfo = doctorService.queryDoctorCityInfoById(doctorId, ucDoctorId);
        if (Objects.isNull(doctorCityInfo) || Objects.isNull(doctorCityInfo.getParentCityId())) {
            log.info("未获取到医生所属的医院信息，不查询sku禁售区域，参数为：{},{},{}", doctorId, ucDoctorId, JSONUtil.toJsonStr(skuIds));
            return Sets.newHashSet();
        }
        // 2.调用b2c，获取区域禁售的sku
        CheckSkuProhibitAreaRequest prohibitAreaRequest = CheckSkuProhibitAreaRequest.builder().areaId(doctorCityInfo.getParentCityId()).skuIds(skuIds).build();
        return b2cFeignClient.checkSkuProhibitArea(prohibitAreaRequest);
    }
}
