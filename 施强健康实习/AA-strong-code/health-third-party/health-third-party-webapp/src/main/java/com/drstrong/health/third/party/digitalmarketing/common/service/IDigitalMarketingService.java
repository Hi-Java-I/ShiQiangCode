package com.drstrong.health.third.party.digitalmarketing.common.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;

public interface IDigitalMarketingService {
    Result<DigitalMarketResult> register(CommonRegisterRequest commonRegisterRequest);

    /**
     * 慧医道——用户注册结果查询接口
     *
     * @param registerCheckRequest
     * @return
     */
    HuiYiDaoModel registerCheck(RegisterCheckRequest registerCheckRequest);

    /**
     * 慧医道——用户加入项目，登录信息Token查询
     *
     * @param projectUserInfoRequest
     * @return
     */
    HuiYiDaoModel projectUserInfo(ProjectUserInfoRequest projectUserInfoRequest);

    /**
     * 慧医道——用户项目奖励待领取信息获取
     * @param projectRewardInfoRequest
     * @return
     */
    HuiYiDaoModel projectRewardInfo(ProjectRewardInfoRequest projectRewardInfoRequest);

    /**
     * 服务内部查询三方信息
     *
     * @param thirdPartyFlag
     * @return
     */
    ThirdPartyApiInformationVO getThirdPartyApiInformationByFlag(Integer thirdPartyFlag);
}
