package cn.strong.letao.work.order.facade.oaworkflow.api;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.user.OaUserInfoDTO;
import feign.Headers;
import feign.RequestLine;

/**
 * OA 用户 api
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:34
 */
@Headers("content-type: application/json; charset=utf-8")
public interface OaUserApi {

    String PREFIX = "/oaapi";

    /**
     * 获取当前登录用户信息
     */
    @RequestLine("POST " + PREFIX + "/orgmanager/getLoginUser.htm")
    Result<OaUserInfoDTO> getUserInfo();
}