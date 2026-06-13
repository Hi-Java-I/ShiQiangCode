package com.drstrong.health.third.party.digitalmarketing.huiyidao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.digitalmarketing.feign.plus.UserFeignPlus;
import com.drstrong.health.third.party.digitalmarketing.huiyidao.properties.HuiYiDaoProperties;
import com.drstrong.health.third.party.digitalmarketing.huiyidao.service.IHuiYiDaoService;
import com.drstrong.health.third.party.digitalmarketing.huiyidao.utils.HuiYiDaoRequestUtils;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Author Zan
 * @Create 2025/3/27 9:25
 * @ClassName: HuiYiDaoServiceImpl
 * @Description : 慧医道ServiceImpl
 */
@Service
@Slf4j
public class HuiYiDaoServiceImpl implements IHuiYiDaoService {

    @Resource
    private HuiYiDaoProperties huiYiDaoProperties;

    @Resource
    private HuiYiDaoRequestUtils huiYiDaoRequestUtils;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private ThirdPartyApiInformationService thirdPartyApiInformationService;

    @Override
    public DigitalMarketResult<HuiYiDaoModel> register(CommonRegisterRequest commonRegisterRequest) {
        // 对象转Map
        commonRegisterRequest.setTimeStamp(Long.toString(System.currentTimeMillis()));
        Map<String, Object> params = BeanUtil.beanToMap(commonRegisterRequest);
        // 必须存在的字段
        Set<String> requiredFields = Sets.newHashSet("userName", "telephone", "roleName", "hospital", "practiceCert", "realNameCert", "timeStamp", "bankInfo");
        // 允许的非必填字段
        Set<String> allowedFields = Sets.newHashSet("province", "city");
        // 校验
        checkRequestParams(params, requiredFields, allowedFields);
        // 走通用调用方法
        DigitalMarketResult<HuiYiDaoModel> result = huiYiDaoRequestUtils.execute(huiYiDaoProperties.getRegisterUrl(), params, HuiYiDaoModel.class);
        log.info("慧医道注册返回结果 result：{}", result);
        if (ObjectUtil.isNull(result)) {
            throw new BusinessException("三方响应解析失败");
        }
        // 签名错误，慧医道三方不会回调(需要手动回调)
        if (DigitalMarketResult.SIGN_ERROR.equals(result.getResultStatus())) {
            // 获取三方apiKey
            ThirdPartyApiInformationEntity entity = thirdPartyApiInformationService.getByThirdPartyFlag(ThirdPartyEnum.HUI_YI_DAO.getValue());
            if (ObjectUtil.isNull(entity)) {
                throw new BusinessException("三方响应解析失败");
            }
            String thirdPartyApiKey = entity.getThirdPartyApiKey();
            // 保存注册/审核结果
            List<ReviewUserStatusRequest> reviewUserStatusRequestList = new ArrayList<>();
            ReviewUserStatusRequest reviewUserStatusRequest = new ReviewUserStatusRequest();
            // 成功即1，失败即4
            reviewUserStatusRequest.setOwnerStatus(ThirdPartyRegisterExamineEnum.REGISTER_FAIL.getValue());
            reviewUserStatusRequest.setOwnerPhone(commonRegisterRequest.getTelephone());
            reviewUserStatusRequest.setOwnerRemarks(result.getReason());
            reviewUserStatusRequestList.add(reviewUserStatusRequest);
            userFeignPlus.reviewUserStatus(thirdPartyApiKey, reviewUserStatusRequestList);
        }
        return result;
    }

    @Override
    public DigitalMarketResult<HuiYiDaoModel> registerCheck(RegisterCheckRequest registerCheckRequest) {
        registerCheckRequest.setTimeStamp(Long.toString(System.currentTimeMillis()));
        Map<String, Object> params = BeanUtil.beanToMap(registerCheckRequest);
        Set<String> requiredFields = Sets.newHashSet("userName", "idCardNo", "timeStamp");
        checkRequestParams(params, requiredFields, Sets.newHashSet());
        return huiYiDaoRequestUtils.execute(huiYiDaoProperties.getRegisterCheckUrl(), params, HuiYiDaoModel.class);
    }

    @Override
    public DigitalMarketResult<HuiYiDaoModel> projectUserInfo(ProjectUserInfoRequest projectUserInfoRequest) {
        projectUserInfoRequest.setTimeStamp(Long.toString(System.currentTimeMillis()));
        Map<String, Object> params = BeanUtil.beanToMap(projectUserInfoRequest);
        Set<String> requiredFields = Sets.newHashSet("userName", "mobile", "timeStamp");
        checkRequestParams(params, requiredFields, Sets.newHashSet());
        return huiYiDaoRequestUtils.execute(huiYiDaoProperties.getProjectUserInfoUrl(), params, HuiYiDaoModel.class);
    }

    @Override
    public DigitalMarketResult<HuiYiDaoModel> projectRewardInfo(ProjectRewardInfoRequest projectRewardInfoRequest) {
        projectRewardInfoRequest.setTimeStamp(Long.toString(System.currentTimeMillis()));
        Map<String, Object> params = BeanUtil.beanToMap(projectRewardInfoRequest);
        Set<String> requiredFields = Sets.newHashSet("projectId", "mobile", "timeStamp");
        checkRequestParams(params, requiredFields, Sets.newHashSet());
        return huiYiDaoRequestUtils.execute(huiYiDaoProperties.getProjectRewardInfoUrl(), params, HuiYiDaoModel.class);
    }

    /**
     * 校验字段
     *
     * @param params
     * @param requiredFields
     * @param allowedFields
     */
    private void checkRequestParams(Map<String, Object> params, Set<String> requiredFields, Set<String> allowedFields) {
        // 必填字段存在性校验
        huiYiDaoRequestUtils.validateRequiredPresence(params, requiredFields);

        // 过滤非法字段
        huiYiDaoRequestUtils.filterIllegalFields(params, allowedFields, requiredFields);

        // 必填字段空值校验（仅校验有值的字段）
        huiYiDaoRequestUtils.validateNotEmpty(params, requiredFields);
    }
}
