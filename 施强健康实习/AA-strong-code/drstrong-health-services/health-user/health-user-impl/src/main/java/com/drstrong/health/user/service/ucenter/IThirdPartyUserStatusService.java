package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.entity.ThirdPartyUserStatus;
import com.drstrong.health.user.vo.ThirdPartyUserStatusVO;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/31 14:55
 * @ClassName: IThirdPartyUserStatusService
 * @Description : 三方用户审核状态Service
 */
public interface IThirdPartyUserStatusService extends IService<ThirdPartyUserStatus> {

    /**
     * 三方回调审核用户状态（新增数据）
     * 目前该业务与健康业务没有任何关系，只需存储即可
     *
     * @param apiKey
     * @param reviewUserStatusRequestList
     */
    void reviewUserStatus(String apiKey, List<ReviewUserStatusRequest> reviewUserStatusRequestList);

    void thirdRegister(ThirdPartyRegisterMqMsg msg);

    void taxDealThirdRegister(List<Long> ucUserIds);

    List<ThirdPartyUserStatus> selectRegisterByPhonesAndThirdPartyType(List<String> phones, Integer value);

    /**
     * 根据电话查询三方回调医生注册/审核信息
     *
     * @param phone
     * @return
     */
    List<ThirdPartyUserStatusVO> queryUserStatusByPhone(String phone);


    void initThirdRegisterData(ActivityCMSDoctorResponse doctor, Integer thirdType, ThirdPartyApiInformationVO info);
}
