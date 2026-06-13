package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.CmsFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.CmsHospitalResponse;
import com.naiterui.ehp.bs.doctor.reponse.TencentMapAddressInfo;
import com.naiterui.ehp.bs.doctor.reponse.TencentMapResponse;
import com.naiterui.ehp.bs.doctor.request.ModifyUnitRequest;
import com.naiterui.ehp.bs.doctor.request.TencentMapRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.PhysicalHospitalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 15:36
 */
@Slf4j
@Service
public class PhysicalHospitalServiceImpl implements PhysicalHospitalService {
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private CmsFeignPlus cmsFeignPlus;

    @Value("${tencent.map.key:3QABZ-CVWCK-6ZEJQ-A37LW-IOX2J-WDBO2}")
    private String tencentMapKey;

    private static final String URL = "https://apis.map.qq.com/ws/place/v1/suggestion";

    @Override
    public List<TencentMapAddressInfo> getTencentMap(TencentMapRequest tencentMapRequest) {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(URL)
                .queryParam("keyword", tencentMapRequest.getKeyword())
                .queryParam("region", tencentMapRequest.getRegion())
                .queryParam("page_index", tencentMapRequest.getPageIndex())
                .queryParam("page_size", tencentMapRequest.getPageSize())
                .queryParam("key", tencentMapKey);
        TencentMapResponse result = restTemplate.getForObject(uriBuilder.toUriString(), TencentMapResponse.class);
        if (result == null && !result.getStatus().equals(0)) {
            log.error("调用腾讯地图接口失败request:{},result:{}", JSONObject.toJSONString(tencentMapRequest), JSONObject.toJSONString(result));
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        return result.getData();
    }

    @Override
    public void saveOrUpdateHospital(ModifyUnitRequest request) {
        request.setOperator(UserUtil.getUserId());
        Result result = cmsFeignPlus.modifyUnit(request);
        if (result == null || !result.getCode().equals(200)) {
            throw new BusinessException(500, result.getMessage());
        }
    }

    @Override
    public CmsHospitalResponse getHospitalById(Integer unitId) {
        CmsHospitalResponse hospitalById = cmsFeignPlus.getHospitalById(unitId);
        String provinceName = StrUtil.isBlank(hospitalById.getProvinceName()) ? "" : hospitalById.getProvinceName();
        String cityName = StrUtil.isBlank(hospitalById.getCityName()) ? "" : hospitalById.getCityName();
        String areaName = StrUtil.isBlank(hospitalById.getAreaName()) ? "" : hospitalById.getAreaName();
        hospitalById.setAddressText(provinceName + "-" + cityName + "-" + areaName);
        return hospitalById;
    }

}
