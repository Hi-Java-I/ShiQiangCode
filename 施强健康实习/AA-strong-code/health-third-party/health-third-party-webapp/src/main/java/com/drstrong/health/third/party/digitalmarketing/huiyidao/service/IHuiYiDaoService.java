package com.drstrong.health.third.party.digitalmarketing.huiyidao.service;

import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;

/**
 * @Author Zan
 * @Create 2025/3/27 9:24
 * @ClassName: IHuiYiDaoService
 * @Description : 慧医道Service类
 */
public interface IHuiYiDaoService {

    /**
     * 慧医道——注册接口
     *
     * @param commonRegisterRequest
     * @return
     */
    DigitalMarketResult<HuiYiDaoModel> register(CommonRegisterRequest commonRegisterRequest);

    /**
     * 慧医道——医生注册结果查询接口
     *
     * @param registerCheckRequest
     * @return
     */
    DigitalMarketResult<HuiYiDaoModel> registerCheck(RegisterCheckRequest registerCheckRequest);

    /**
     * 慧医道——用户加入项目，获取登录信息Token
     *
     * @param projectUserInfoRequest
     * @return
     */
    DigitalMarketResult<HuiYiDaoModel> projectUserInfo(ProjectUserInfoRequest projectUserInfoRequest);

    /**
     * 慧医道——用户项目奖励待领取信息获取
     * @param projectRewardInfoRequest
     * @return
     */
    DigitalMarketResult<HuiYiDaoModel> projectRewardInfo(ProjectRewardInfoRequest projectRewardInfoRequest);
}
