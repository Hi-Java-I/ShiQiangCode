package com.drstrong.health.third.party.followCustomForm.remote.plus;

import cn.strong.common.base.Result;
import cn.strong.form.api.FormFillRemoteApi;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.followCustomForm.remote.FollowCustomFormRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 表单填写远程接口plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:24 2025/3/11
 * @description ：表单填写远程接口plus
 */
@Component
@Slf4j
public class FollowCustomFormFillRemoteApiPlus {

    @Resource
    private FollowCustomFormRemoteApi followCustomFormRemoteApi;

    /**
     * 获取动态表单填充内容列表
     * @param fillIds  填充内容id
     * @param userId    用户id
     * @return
     */
    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        try {
            Result<List<FormFillResponse>> result = followCustomFormRemoteApi.queryFormFillList(fillIds, userId);
            if (!result.getSuccess()) {
                log.error("获取动态表单填充内容列表查询失败，fillIds:{},userId:{}", fillIds, userId);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("获取动态表单填充内容列表查询成功，fillIds:{},userId:{}", fillIds, userId);
            return result.getData();
        }catch (Exception e) {
            log.error("获取动态表单填充内容列表查询异常，fillIds:{},userId:{},error:{}", fillIds, userId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
