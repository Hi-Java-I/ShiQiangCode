package com.drstrong.health.message.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.request.*;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import com.drstrong.health.message.service.notice.strategy.AppFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 消息中心（对接中台）
 * @author gujiadi@cnstrong.cn
 * @date 2023/2/2
 */
@RestController
@RequestMapping("/api")
public class NoticeCenterController {

    @Resource
    AppFactory appFactory;

    /**
     * 新增消息
     */
    @PostMapping("/msg/add")
    public Result<String> msgAdd(@RequestBody NoticeAddRequest noticeAddRequest) {
        return Result.success( appFactory.getAppStrategy(noticeAddRequest.getTerminalCode()).msgAdd(noticeAddRequest),"");
    }

    /**
     * 批量删除消息
     */
    @GetMapping("/msg/del")
    public Result<Void> msgDel(@RequestBody NoticeDelRequest noticeDelRequest) {
        appFactory.getAppStrategy(noticeDelRequest.getTerminalCode()).msgDel(noticeDelRequest);
        return Result.success();
    }

    /**
     * 根据组织ID/标签id获取下一级组织和人及部门及下级所有人数总和
     */
    @GetMapping("/org/userAndOrgAndCount/{orgId}/{terminalCode}")
    public Result<OrgAndUserResponse> userAndOrgAndCount(@PathVariable("orgId") Integer orgId, @PathVariable("terminalCode") String terminalCode) {
        return Result.success(appFactory.getAppStrategy(terminalCode).userAndOrgAndCount(orgId));
    }

    /**
     * 根据部门名称（标签名称）或人员名称模糊搜索，组织或人员最多显示20条
     */
    @PostMapping("/org/queryOrgUserInfo")
    public Result<OrgAndUserInfoResponse> queryOrgUserInfo(@RequestBody QueryOrgUserRequest queryOrgUserRequest) {
        return Result.success(appFactory.getAppStrategy(queryOrgUserRequest.getTerminalCode()).queryOrgUserInfo(queryOrgUserRequest));
    }

    /**
     * 根据组织ids及其子组织 /标签id获取对应人员
     */
    @PostMapping("/org/listUserIdsByOrgSonIds")
    public Result<List<Long>> listUserIdsByOrgSonIds(@RequestBody QueryOrgInfoRequest queryOrgInfoRequest) {
        return Result.success(appFactory.getAppStrategy(queryOrgInfoRequest.getTerminalCode()).listUserIdsByOrgSonIds(queryOrgInfoRequest));
    }

    /**
     * 根据批量部门id(标签)获取部门名称及id
     */
    @PostMapping("/org/listByIds")
    public Result<List<OrgResponse>> orgListByIds(@RequestBody QueryOrgInfoRequest queryOrgInfoRequest) {
        return Result.success(appFactory.getAppStrategy(queryOrgInfoRequest.getTerminalCode()).orgListByIds(queryOrgInfoRequest));
    }

    /**
     * 根据用户ids获取用户信息（id，姓名）
     */
    @PostMapping("/user/listByIds")
    public Result<List<UserQueryResponse>> userListByIds(@RequestBody QueryUserInfoRequest queryUserInfoRequest) {
        return Result.success(appFactory.getAppStrategy(queryUserInfoRequest.getTerminalCode()).userListByIds(queryUserInfoRequest));
    }
}
