package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.message.model.request.QueryOrgInfoRequest;
import com.drstrong.health.message.model.request.QueryOrgUserRequest;
import com.drstrong.health.message.model.request.QueryUserInfoRequest;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * CMS服务调用
 *
 * @author gujiadi@cnstrong.cn
 * @date 2023/2/3
 */
@FeignClient(name = ServiceNameConstants.CMS)
public interface ICmsFeignClient {

    @RequestMapping("/inner/notice/userAndOrgAndCount")
    OrgAndUserResponse userAndOrgAndCount(@RequestParam("appType") Integer orgId);

    @RequestMapping("/inner/notice/queryOrgUserInfo")
    OrgAndUserInfoResponse queryOrgUserInfo(@RequestBody QueryOrgUserRequest queryOrgUserRequest);

    @RequestMapping("/inner/notice/listUserIdsByOrgSonIds")
    List<Long> listUserIdsByOrgSonIds(@RequestBody QueryOrgInfoRequest queryOrgInfoRequest);

    @RequestMapping("/inner/notice/orgListByIds")
    List<OrgResponse> orgListByIds(@RequestBody QueryOrgInfoRequest queryOrgInfoRequest);

    @RequestMapping("/inner/notice/userListByIds")
    List<UserQueryResponse> userListByIds(@RequestBody QueryUserInfoRequest queryUserInfoRequest);
}
