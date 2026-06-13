package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.message.model.request.QueryOrgInfoRequest;
import com.drstrong.health.message.model.request.QueryOrgUserRequest;
import com.drstrong.health.message.model.request.QueryUserInfoRequest;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@RestController
@RequestMapping("/inner/notice")
public class InnerNoticeController {

    @Autowired
    private DoctorLabelService doctorLabelService;

    /**
     * 根据组织ID/标签id获取下一级组织和人及部门及下级所有人数总和
     */
    @RequestMapping("/userAndOrgAndCount")
    public OrgAndUserResponse userAndOrgAndCount(@RequestParam("appType") Integer orgId) {
        return doctorLabelService.userAndOrgAndCount(orgId);
    }

    /**
     * 根据部门名称（标签名称）或人员名称模糊搜索，组织或人员最多显示20条
     */
    @RequestMapping("/queryOrgUserInfo")
    public OrgAndUserInfoResponse queryOrgUserInfo(@RequestBody QueryOrgUserRequest queryOrgUserRequest) {
        return doctorLabelService.queryOrgUserInfo(queryOrgUserRequest);
    }

    /**
     * 根据组织ids及其子组织 /标签id获取对应人员
     */
    @RequestMapping("/listUserIdsByOrgSonIds")
    public List<Long> listUserIdsByOrgSonIds(@RequestBody QueryOrgInfoRequest queryOrgInfoRequest) {
        return doctorLabelService.listUserIdsByOrgSonIds(queryOrgInfoRequest);
    }

    /**
     * 根据批量部门id(标签)获取部门名称及id
     */
    @RequestMapping("/orgListByIds")
    public List<OrgResponse> orgListByIds(@RequestBody QueryOrgInfoRequest queryOrgInfoRequest) {
        return doctorLabelService.orgListByIds(queryOrgInfoRequest);
    }

    /**
     * 根据用户ids获取用户信息（id，姓名）
     */
    @RequestMapping("/userListByIds")
    public List<UserQueryResponse> userListByIds(@RequestBody QueryUserInfoRequest queryUserInfoRequest) {
        return doctorLabelService.userListByIds(queryUserInfoRequest);
    }
}
