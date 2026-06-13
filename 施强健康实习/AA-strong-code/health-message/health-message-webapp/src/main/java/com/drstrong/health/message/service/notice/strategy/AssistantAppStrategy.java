package com.drstrong.health.message.service.notice.strategy;

import com.drstrong.health.message.enums.TerminalCodeEnum;
import com.drstrong.health.message.model.request.*;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Slf4j
@Service
public class AssistantAppStrategy extends AppStrategy {

    @Override
    public TerminalCodeEnum getAppTypeEnum() {
        return TerminalCodeEnum.ASSISTANT;
    }

    @Override
    public String msgAdd(NoticeAddRequest noticeAddRequest) {
        return null;
    }

    @Override
    public void msgDel(NoticeDelRequest noticeDelRequest) {

    }

    @Override
    public OrgAndUserResponse userAndOrgAndCount(Integer orgId) {
        return null;
    }

    @Override
    public OrgAndUserInfoResponse queryOrgUserInfo(QueryOrgUserRequest queryOrgUserRequest) {
        return null;
    }

    @Override
    public List<Long> listUserIdsByOrgSonIds(QueryOrgInfoRequest queryOrgInfoRequest) {
        return null;
    }

    @Override
    public List<OrgResponse> orgListByIds(QueryOrgInfoRequest queryOrgInfoRequest) {
        return null;
    }

    @Override
    public List<UserQueryResponse> userListByIds(QueryUserInfoRequest queryUserInfoRequest) {
        return null;
    }
}
