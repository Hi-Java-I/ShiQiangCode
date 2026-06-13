package com.drstrong.health.third.party.face.tencent.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.finance.model.request.AddFaceDataRequest;
import com.drstrong.health.finance.model.request.QueryFaceDataRequest;
import com.drstrong.health.finance.model.request.UpdateFaceDataRequest;
import com.drstrong.health.finance.model.response.UcFaceResponse;
import com.drstrong.health.third.party.face.tencent.dto.response.TencentResult;
import com.drstrong.health.third.party.face.tencent.remote.FaceRemotePlus;
import com.drstrong.health.third.party.face.tencent.remote.FileRemotePlus;
import com.drstrong.health.third.party.face.tencent.service.IFinanceService;
import com.drstrong.health.third.party.his.feign.model.ByteUploadRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 14:34
 */
@Service
@Slf4j
public class FinanceServiceImpl implements IFinanceService {

    @Resource
    private FaceRemotePlus faceRemotePlus;

    @Resource
    private FileRemotePlus fileRemotePlus;

    @Async("asyncServiceExecutor")
    @Override
    public void addFaceData(String orderNo, Long ucUserId, Integer role) {
        AddFaceDataRequest addFaceDataRequest = new AddFaceDataRequest(ucUserId, role, orderNo);
        faceRemotePlus.addFaceData(addFaceDataRequest);
    }

    @Async("asyncServiceExecutor")
    @Override
    @Retryable(value = BusinessException.class, backoff = @Backoff(delay = 2000))
    public void updateFaceData(TencentResult<TencentQueryFaceResponse> execute) {

        if (null == execute || null == execute.getResult() || StrUtil.isEmpty(execute.getResult().getPhoto())) {
            throw new BusinessException(Optional.ofNullable(execute).map(TencentResult::getMsg).orElse("腾讯云获取图片异常"));
        }

        TencentQueryFaceResponse result = execute.getResult();

        QueryFaceDataRequest queryFaceDataRequest = new QueryFaceDataRequest();
        queryFaceDataRequest.setFaceOrderSn(result.getOrderNo());
        queryFaceDataRequest.setIsSuccess(false);
        UcFaceResponse ucFaceResponse = faceRemotePlus.queryFaceData(queryFaceDataRequest);

        UpdateFaceDataRequest updateFaceDataRequest = BeanUtil.toBean(ucFaceResponse, UpdateFaceDataRequest.class);

        Object[] objects = {ucFaceResponse.getAccountType() + "-" + ucFaceResponse.getUcUserId(), result.getOrderNo()};
        updateFaceDataRequest.setFaceUrl(fileRemotePlus.uploadWithFiles(new ByteUploadRequest(14, objects, null, Base64.decodeBase64(result.getPhoto()))).get(0));
        updateFaceDataRequest.setFaceCode(execute.getCode());
        updateFaceDataRequest.setFaceMessage(execute.getMsg());
        //is success
        faceRemotePlus.updateFaceData(updateFaceDataRequest);
    }

    @Recover
    public void recover(BusinessException businessException, TencentResult<TencentQueryFaceResponse> execute) {
        UpdateFaceDataRequest updateFaceDataRequest = new UpdateFaceDataRequest();
        updateFaceDataRequest.setFaceCode(Optional.ofNullable(execute).map(TencentResult::getCode).orElse(ResultStatus.ERROR.getCode()));
        updateFaceDataRequest.setFaceMessage(businessException.getMessage());

        //is fail
        faceRemotePlus.updateFaceData(updateFaceDataRequest);
        log.error("人脸核身结果查询:{}", businessException.getMessage());
    }


}
