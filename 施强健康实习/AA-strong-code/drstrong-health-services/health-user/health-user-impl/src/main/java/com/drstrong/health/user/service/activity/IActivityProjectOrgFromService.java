package com.drstrong.health.user.service.activity;

import com.drstrong.health.user.dto.request.activity.ActivityFromDefinitionRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromQrCodeRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromWeChatRequest;
import com.drstrong.health.user.vo.activity.ActivityProjectFromQrCodeVO;
import com.drstrong.health.user.vo.activity.ActivityProjectFromWeChatVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgFromVO;

import java.util.List;

/**
 * @ClassName IActivityProjectOrgFromService
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 10:49
 */
public interface IActivityProjectOrgFromService {

    /**
     * 查询表单数据接口
     * @return
     */
    ActivityProjectOrgFromVO getFormDefinition(ActivityFromDefinitionRequest request);

    /**
     * 获取项目微信分享内容
     * @return
     */
    ActivityProjectFromWeChatVO getFormWeChatMessage(ActivityFromWeChatRequest request);

    /**
     * 获取项目微信分享内容
     * @return
     */
    List<ActivityProjectFromQrCodeVO> getFormQrCodeMessage(List<ActivityFromQrCodeRequest> request);
}
