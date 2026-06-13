package com.drstrong.health.user.service.feedback.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.user.dao.FeedbackDao;
import com.drstrong.health.user.dao.UcUserDao;
import com.drstrong.health.user.entity.FeedbackEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.PatientErrorCodeEnum;
import com.drstrong.health.user.service.feedback.IFeedbackService;
import com.drstrong.health.user.vo.FeedbackVO;
import com.vdurmont.emoji.EmojiManager;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <p>
 * 用户使用反馈表 服务实现类
 * </p>
 *
 * @author zkp
 * @since 2021-09-04
 */
@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackDao, FeedbackEntity> implements IFeedbackService {

    @Autowired
    private FeedbackDao feedbackDao;

    @Autowired
    private UcUserDao ucUserDao;

    @Override
    public Result add(FeedbackVO feedbackVO){
        if (feedbackVO.getFeedbackType() == null){
            return Result.failed(PatientErrorCodeEnum.FEEDBACK_PARAM_ERROR, "反馈类型不能为空");
        }
        if (StringUtils.isEmpty(feedbackVO.getFeedbackDetail())){
            return Result.failed(PatientErrorCodeEnum.FEEDBACK_PARAM_ERROR, "反馈详情不能为空");
        }
//        if (StringUtils.isEmpty(feedbackVO.getPhone())){
//            return Result.failed(PatientErrorCodeEnum.FEEDBACK_PARAM_ERROR, "手机号不能为空");
//        }

        if (EmojiManager.containsEmoji(feedbackVO.getFeedbackDetail())){
            return Result.failed(PatientErrorCodeEnum.FEEDBACK_PARAM_ERROR, "不允许输入Emoji表情");
        }

        FeedbackEntity feedbackEntity = new FeedbackEntity();
        BeanUtil.copyProperties(feedbackVO, feedbackEntity);

        Long userId = UserUtil.getUserId();
        UcUserEntity ucUserEntity = ucUserDao.selectById(userId);
        feedbackEntity.setUserId(userId);
        feedbackEntity.setUserName(StringUtils.isNotEmpty(ucUserEntity.getRealName()) ? ucUserEntity.getRealName() : ucUserEntity.getNickname());
        feedbackEntity.setPhone(StrUtil.isBlank(feedbackVO.getPhone()) ? ucUserEntity.getMobile() : feedbackVO.getPhone());

        // header中获取来源
        String source = RequestContextHolderUtil.getRequest().getHeader("_o");
        feedbackEntity.setFeedbackSource(Integer.valueOf(source));
        feedbackEntity.setFeedbackLogs(feedbackVO.getLogs());
        feedbackDao.insert(feedbackEntity);
        return Result.success();
    }


}
