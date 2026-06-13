package com.drstrong.health.third.party.digitalmarketing.healthtask.service;



import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.AddBacklogRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.AddBacklogResponse;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.BuildThirdPartyUrlResponse;
import com.drstrong.health.third.party.model.digitalmarketing.healthway.response.HealthWayResult;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/25 11:13
 * @ClassName: IHealthTaskService
 * @Description : 施强健康提供给各个三方平台的通用Service
 */
public interface IHealthTaskService {

    /**
     * 添加医生待办事项
     *
     * @param backlogRequest
     * @return
     */
    AddBacklogResponse addDoctorBacklog(AddBacklogRequest backlogRequest) throws Exception;

    /**
     * 审核用户状态
     *
     * @param userStatusRequestList
     */
    void reviewUserStatus(List<ReviewUserStatusRequest> userStatusRequestList);

    /**
     * 提供二次握手的URL
     *
     * @param thirdPartyUserId
     * @param ts
     * @param sign
     * @param state
     * @return
     */
    HealthWayResult healthWayHandshake(String thirdPartyUserId, String ts, String sign, String state);

    /**
     * 拼接三方免登录URL
     *
     * @param thirdPartyType
     * @param username
     * @param mobile
     * @param thirdPartyUrl
     * @return
     * @throws Exception
     */
    BuildThirdPartyUrlResponse buildThirdPartyUrl(Integer thirdPartyType, String username, String mobile, String thirdPartyUrl) throws Exception;
}
