package com.drstrong.health.user.service.feedback;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.entity.FeedbackEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.vo.FeedbackVO;

/**
 * <p>
 * 用户使用反馈表 服务类
 * </p>
 *
 * @author zkp
 * @since 2021-09-04
 */
public interface IFeedbackService extends IService<FeedbackEntity> {

    /**
     * 添加用户反馈
     * @param feedbackVO
     * @return
     */
    Result add(FeedbackVO feedbackVO);

}
