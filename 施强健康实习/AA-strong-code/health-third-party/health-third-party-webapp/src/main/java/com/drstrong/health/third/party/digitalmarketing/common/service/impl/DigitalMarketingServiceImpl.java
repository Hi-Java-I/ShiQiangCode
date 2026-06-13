package com.drstrong.health.third.party.digitalmarketing.common.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.digitalmarketing.common.service.IDigitalMarketingService;
import com.drstrong.health.third.party.digitalmarketing.healthway.service.IHealthWayService;
import com.drstrong.health.third.party.digitalmarketing.huiyidao.service.IHuiYiDaoService;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.healthway.response.HealthWayModel;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class DigitalMarketingServiceImpl implements IDigitalMarketingService {

    @Resource
    private IHealthWayService healthWayService;

    @Resource
    private IHuiYiDaoService huiYiDaoService;

    @Resource
    private ThirdPartyApiInformationService thirdPartyApiInformationService;

    @Override
    public Result<DigitalMarketResult> register(CommonRegisterRequest commonRegisterRequest) {
        if (ThirdPartyEnum.HEALTH_WAY.getValue().equals(commonRegisterRequest.getBusinessType())) {
            DigitalMarketResult<HealthWayModel> result = healthWayService.register(commonRegisterRequest);
            return Result.success(result);
        } else if (ThirdPartyEnum.HUI_YI_DAO.getValue().equals(commonRegisterRequest.getBusinessType())) {
            DigitalMarketResult<HuiYiDaoModel> result = huiYiDaoService.register(commonRegisterRequest);
            return Result.success(result);
        }
        throw new BusinessException("不支持该业务类型");
    }

    @Override
    public HuiYiDaoModel registerCheck(RegisterCheckRequest registerCheckRequest) {
        DigitalMarketResult<HuiYiDaoModel> result = huiYiDaoService.registerCheck(registerCheckRequest);
        if (ObjectUtil.isNull(result) || ObjectUtil.notEqual(DigitalMarketResult.SUCCESS_CODE, result.getResultStatus())) {
            throw new BusinessException((ObjectUtil.isNotNull(result) ? result.getReason() : "三方响应解析失败"));
        }
        return result.getData();
    }

    @Override
    public HuiYiDaoModel projectUserInfo(ProjectUserInfoRequest projectUserInfoRequest) {
        DigitalMarketResult<HuiYiDaoModel> result = huiYiDaoService.projectUserInfo(projectUserInfoRequest);
        if (ObjectUtil.isNull(result) || ObjectUtil.notEqual(DigitalMarketResult.SUCCESS_CODE, result.getResultStatus())) {
            throw new BusinessException((ObjectUtil.isNotNull(result) ? result.getReason() : "三方响应解析失败"));
        }
        return result.getData();
    }

    @Override
    public HuiYiDaoModel projectRewardInfo(ProjectRewardInfoRequest projectRewardInfoRequest) {
        DigitalMarketResult<HuiYiDaoModel> result = huiYiDaoService.projectRewardInfo(projectRewardInfoRequest);
        if (ObjectUtil.isNull(result) || ObjectUtil.notEqual(DigitalMarketResult.SUCCESS_CODE, result.getResultStatus())) {
            throw new BusinessException((ObjectUtil.isNotNull(result) ? result.getReason() : "三方响应解析失败"));
        }
        return result.getData();
    }

    @Override
    public ThirdPartyApiInformationVO getThirdPartyApiInformationByFlag(Integer thirdPartyFlag) {
        if (ObjectUtil.isNull(thirdPartyFlag)){
            return null;
        }
        ThirdPartyApiInformationEntity byThirdPartyFlag = thirdPartyApiInformationService.getByThirdPartyFlag(thirdPartyFlag);
        if (ObjectUtil.isNull(byThirdPartyFlag)){
            return null;
        }
        return BeanUtil.copyProperties(byThirdPartyFlag, ThirdPartyApiInformationVO.class);
    }
}
