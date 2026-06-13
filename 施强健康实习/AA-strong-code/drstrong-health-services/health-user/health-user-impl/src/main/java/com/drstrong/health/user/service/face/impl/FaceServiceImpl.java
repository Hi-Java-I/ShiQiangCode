package com.drstrong.health.user.service.face.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.face.tencent.request.TencentFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.request.TencentQueryFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;
import com.drstrong.health.user.cache.FaceCacheManager;
import com.drstrong.health.user.domain.face.FaceContext;
import com.drstrong.health.user.domain.face.IdentityContext;
import com.drstrong.health.user.dto.response.FaceResponse;
import com.drstrong.health.user.enums.FaceSceneSwitchEnum;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.properties.face.FaceProperties;
import com.drstrong.health.user.remote.TencentFaceRemoteApiPlus;
import com.drstrong.health.user.service.face.IFaceService;
import com.drstrong.health.user.utils.VersionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.UUID;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 10:07
 */
@Slf4j
@Service
public class FaceServiceImpl implements IFaceService {
    @Resource
    private IdentityFactory identityFactory;

    @Resource
    private FaceProperties faceProperties;

    @Resource
    private FaceCacheManager faceCacheManager;

    @Resource
    private TencentFaceRemoteApiPlus tencentFaceRemoteApiPlus;

    @Override
    public FaceResponse process(FaceContext faceContext) {
        Ensure.that(faceContext).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(faceContext.isLegal()).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        FaceResponse faceResponse = new FaceResponse();

        // 1. 版本开关
        if (Boolean.TRUE.equals(VersionUtils.checkOldVersion(faceProperties.getFaceLimitVersion()))) {
            return faceResponse;
        }

        // 2. 查询身份信息
        IdentityContext identityContext = identityFactory.getIdentityContext(faceContext);


        // 3. 查询场景开关是否开启
        if (Boolean.FALSE.equals(isFaceSwitchOn(faceContext.getFaceSceneSwitch()))) {
            log.info("场景：{}, 人脸识别开关已关闭", FaceSceneSwitchEnum.getDescriptionByValue(faceContext.getFaceSceneSwitch()));
            return faceResponse;
        }

        // 4. 过滤白名单
        if (Boolean.TRUE.equals(isInWhiteList(faceContext.getUcUserId()))) {
            log.info("用户：{}，存在人脸识别白名单跳过校验", faceContext.getUcUserId());
            return faceResponse;
        }

        // 5. 校验识别次数
        // todo delKey
        if (Boolean.TRUE.equals(faceCacheManager.isExceeded(faceContext.getUcUserId()))) {
            log.info("用户：{}，超出人脸识别最大限次：{}", faceContext.getUcUserId(), faceProperties.getFaceLimitMax());
            throw new BusinessException(ServerErrorCodeEnum.FACE_MAX_TIMES_EXCEEDED);
        }

        // 6. 服务端校验
        if (Boolean.TRUE.equals(valid(faceContext))) {
            return faceResponse;
        }

        // 7. 填充刷脸参数
        return fillFaceResponse(faceResponse, identityContext, faceContext.getUcUserId());
    }

    private Boolean valid(FaceContext faceContext) {
        String orderNO = faceCacheManager.getOrderNO(faceContext.getUcUserId());
        if (CharSequenceUtil.isNotEmpty(orderNO)) {
            faceCacheManager.delOrderNo(faceContext.getUcUserId());
            // 服务端校验开关
            if (Boolean.TRUE.equals(faceProperties.getValidSwitch())) {
                Result<TencentQueryFaceResponse> tencentQueryFaceResponseResult = tencentFaceRemoteApiPlus.queryFaceRecord(buildTencentQueryFaceRequest(orderNO));
                if (Boolean.TRUE.equals(tencentQueryFaceResponseResult.isSuccess())) {
                    return true;
                } else {
                    log.warn("查询腾讯云服务器，人脸校验失败，用户：{}， orderNo：{}", faceContext.getUcUserId(), orderNO);
                }
            } else {
                return true;
            }
        }
        return false;
    }

    private String getRandomOrderNo() {
        return UUID.randomUUID().toString().replace("-", "");
    }


    private FaceResponse fillFaceResponse(FaceResponse faceResponse, IdentityContext identityContext, Long ucUserId) {
        String randomOrderNo = getRandomOrderNo();

        TencentFaceRequest tencentFaceRequest = buildTencentFaceRequest(identityContext, randomOrderNo, ucUserId);
        Result<TencentFaceResponse> faceId = tencentFaceRemoteApiPlus.getFaceId(tencentFaceRequest);
        if (faceId.isSuccess()) {
            TencentFaceResponse data = faceId.getData();
            faceResponse.setNeedFace(true);
            faceResponse.setFaceId(data.getFaceId());
            faceResponse.setOrderNo(data.getOrderNo());
            faceResponse.setNonce(data.getNonce());
            faceResponse.setBizSeqNo(data.getBizSeqNo());
            faceResponse.setOptimalDomain(data.getOptimalDomain());
            faceResponse.setOriCode(data.getOriCode());
            faceResponse.setSign(data.getSign());
            faceResponse.setUserId(ucUserId);
            faceResponse.setTransactionTime(data.getTransactionTime());

            faceCacheManager.setOrderNO(ucUserId, randomOrderNo);
            return faceResponse;
        } else {
            throw new BusinessException(faceId.getMsg());
        }
    }

    private TencentFaceRequest buildTencentFaceRequest(IdentityContext identityContext, String orderNo, Long ucUserId) {
        TencentFaceRequest tencentFaceRequest = new TencentFaceRequest();
        tencentFaceRequest.setIdNo(identityContext.getIdNo());
        tencentFaceRequest.setName(identityContext.getName());
        tencentFaceRequest.setOrderNo(orderNo);
        tencentFaceRequest.setUserId(String.valueOf(ucUserId));
        return tencentFaceRequest;
    }

    private TencentQueryFaceRequest buildTencentQueryFaceRequest(String orderNo) {
        TencentQueryFaceRequest tencentQueryFaceRequest = new TencentQueryFaceRequest();
        tencentQueryFaceRequest.setOrderNo(orderNo);
        return tencentQueryFaceRequest;
    }

    private Boolean isInWhiteList(Long ucUserId) {
        return faceProperties.getFaceWhiteList().contains(ucUserId);
    }

    private Boolean isFaceSwitchOn(Integer faceSceneSwitch) {
        if (FaceSceneSwitchEnum.isRecord(faceSceneSwitch)) {
            return faceProperties.getRecordSwitch();
        } else if (FaceSceneSwitchEnum.isSignContract(faceSceneSwitch)) {
            return faceProperties.getSignSwitch();
        } else {
            throw new UnsupportedOperationException("暂不支持");
        }
    }
}
