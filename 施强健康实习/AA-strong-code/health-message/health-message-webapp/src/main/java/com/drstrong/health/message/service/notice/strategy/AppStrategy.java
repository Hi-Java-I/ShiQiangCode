package com.drstrong.health.message.service.notice.strategy;

import com.drstrong.health.message.enums.TerminalCodeEnum;
import com.drstrong.health.message.model.request.*;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;

import java.util.List;

/**
 * (对接中台消息中心)
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
public abstract class AppStrategy {

    public abstract TerminalCodeEnum getAppTypeEnum();

    /**
     * 新增消息
     */
    public abstract String msgAdd(NoticeAddRequest noticeAddRequest);

    /**
     * 批量删除消息
     */
    public abstract void msgDel(NoticeDelRequest noticeDelRequest);

    /**
     * 根据组织ID/标签id获取下一级组织和人及部门及下级所有人数总和
     */
    public abstract OrgAndUserResponse userAndOrgAndCount(Integer orgId);

    /**
     * 根据部门名称（标签名称）或人员名称模糊搜索，组织或人员最多显示20条
     */
    public abstract OrgAndUserInfoResponse queryOrgUserInfo(QueryOrgUserRequest queryOrgUserRequest);

    /**
     * 根据组织ids及其子组织 /标签id获取对应人员
     */
    public abstract List<Long> listUserIdsByOrgSonIds(QueryOrgInfoRequest queryOrgInfoRequest);

    /**
     * 根据批量部门id(标签)获取部门名称及id
     */
    public abstract List<OrgResponse> orgListByIds(QueryOrgInfoRequest queryOrgInfoRequest);

    /**
     * 根据用户ids获取用户信息（id，姓名）
     */
    public abstract List<UserQueryResponse> userListByIds(QueryUserInfoRequest queryUserInfoRequest);

}
