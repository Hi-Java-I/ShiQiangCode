package com.drstrong.health.third.party.followCustomForm.service.impl;

import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.third.party.followCustomForm.remote.plus.FollowCustomFormFillRemoteApiPlus;
import com.drstrong.health.third.party.followCustomForm.service.IFollowCustomFormFillService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wuheng
 */
@Service
public class FollowCustomFormFillServiceImpl implements IFollowCustomFormFillService {

    @Resource
    private FollowCustomFormFillRemoteApiPlus followCustomFormFillRemoteApiPlus;

    @Override
    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        return followCustomFormFillRemoteApiPlus.queryFormFillList(fillIds, userId);
    }
}
