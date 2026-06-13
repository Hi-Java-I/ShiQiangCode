package com.drstrong.health.user.service.source.Impl;

import com.alibaba.excel.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.dto.MedicalGroupDTO;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.request.source.payload.CooperationHospitalRequest;
import com.drstrong.health.user.service.source.ISourceService;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import com.drstrong.health.user.service.source.strategy.loader.DynamicStrategyLoader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Service
@Slf4j
public class SourceServiceImpl implements ISourceService {

    @Resource
    private DynamicStrategyLoader strategyLoader;

    @Value("${hospital.group.config:}")
    private String groupConfigJson;

    @Override
    public Object dynamicScanInfo(SourceCommonRequest sourceCommonRequest) {
        SourceStrategy sourceStrategy = strategyLoader.loadSourceStrategy(sourceCommonRequest);
        return sourceStrategy.execute(sourceCommonRequest);
    }
   @Override
   public MedicalGroupDTO getGroupInfo(Long groupCode) {
       if (groupCode == null) {
           throw new BusinessException("groupCode 不能为空");
       }
       if (StringUtils.isBlank(groupConfigJson)) {
           throw new BusinessException("未配置 hospital.group.config");
       }

       JSONObject root = JSON.parseObject(groupConfigJson);
       JSONObject groupObj = root.getJSONObject(String.valueOf(groupCode));
       if (groupObj == null) {
           throw new BusinessException("未找到对应集团配置: " + groupCode);
       }

       return groupObj.toJavaObject(MedicalGroupDTO.class);
   }



}