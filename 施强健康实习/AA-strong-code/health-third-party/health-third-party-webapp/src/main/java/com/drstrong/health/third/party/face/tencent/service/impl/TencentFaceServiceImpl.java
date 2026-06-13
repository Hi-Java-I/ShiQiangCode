package com.drstrong.health.third.party.face.tencent.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.third.party.face.tencent.dto.request.TencentRequest;
import com.drstrong.health.third.party.face.tencent.dto.response.TencentResult;
import com.drstrong.health.third.party.face.tencent.properties.TencentProperties;
import com.drstrong.health.third.party.face.tencent.service.IFaceService;
import com.drstrong.health.third.party.face.tencent.service.IFinanceService;
import com.drstrong.health.third.party.face.tencent.utils.TencentRequestUtil;
import com.drstrong.health.third.party.model.face.tencent.request.TencentFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.request.TencentQueryFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 14:34
 */
@Service
@Slf4j
public class TencentFaceServiceImpl implements IFaceService {
    @Resource
    private TencentProperties tencentProperties;

    @Resource
    private TencentRequestUtil tencentRequestUtil;

    @Resource
    private IFinanceService financeService;

    @Value("${app.id.under.line:false}")
    private boolean appIdUnderLine;


    @Override
    public TencentResult<TencentFaceResponse> getFaceId(TencentFaceRequest tencentFaceRequest) {
        Ensure.that(tencentFaceRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        TencentRequest tencentRequest = new TencentRequest();
        tencentRequest.setAppIdUnderLine(appIdUnderLine);
        tencentRequest.setUrl(tencentProperties.getFaceUrl());
        tencentRequest.setParams(BeanUtil.beanToMap(tencentFaceRequest, false, true));
        TencentResult<TencentFaceResponse> execute = tencentRequestUtil.execute(tencentRequest, TencentFaceResponse.class);
        TencentFaceResponse result = execute.getResult();
        TencentFaceResponse tencentFaceResponse = BeanUtil.toBean(result, TencentFaceResponse.class);
        tencentFaceResponse.setNonce(tencentRequest.getNonce());
        tencentFaceResponse.setSign(tencentRequestUtil.getClientSign(tencentFaceRequest.getUserId(), tencentRequest.getNonce()));
        execute.setResult(tencentFaceResponse);

        long ucUserId = 0L;
        try {
            ucUserId = Long.parseLong(tencentFaceRequest.getUserId());
        } catch (Exception e) {
            log.info("用户中心转换失败 ucUserId:{}", tencentFaceRequest.getUserId());
        }
        financeService.addFaceData(tencentFaceRequest.getOrderNo(), ucUserId, AccountTypeEnum.DOCTOR.getValue());
        return execute;
    }


    @Override
    public TencentResult<TencentQueryFaceResponse> queryFaceRecord(TencentQueryFaceRequest tencentQueryFaceRequest) {
        Ensure.that(tencentQueryFaceRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        TencentRequest tencentRequest = new TencentRequest();
        tencentRequest.setUrl(tencentProperties.getQueryFaceUrl());
        tencentRequest.setParams(BeanUtil.beanToMap(tencentQueryFaceRequest, false, true));
        TencentResult<TencentQueryFaceResponse> execute = tencentRequestUtil.execute(tencentRequest, TencentQueryFaceResponse.class);
        financeService.updateFaceData(execute);
        return execute;
    }


}
