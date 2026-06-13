package com.drstrong.health.user.client;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.user.constants.StrongPath;
import com.drstrong.health.user.dto.ErpIdRegisterDTO;
import com.drstrong.health.user.dto.MobileRegisterDTO;
import com.drstrong.health.user.dto.WxUnionIdRegisterDTO;
import com.drstrong.health.user.properties.strong.StrongAccountProperties;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @description 施强用户中台客户端
 * @createDate 2021/8/30 13:57
 */
@Slf4j
public class StrongAccountClient {

    private static final Integer SUCCESS_CODE = 200;

    private StrongAccountClient() {

    }

    public static JSONObject bindWxUnionId(String unionId, Long userId) {
        String url = StrongAccountProperties.getUrl(StrongPath.BIND_THIRD_PART);
        Map<String, Object> params = Maps.newHashMap();
        //  params.put("mobile", mobile);
        String response = HttpUtil.get(url, params);
        return JSON.parseObject(response);
    }


    public static void modifyMobile(String mobile, Long userId) {
        String url = StrongAccountProperties.getUrl(StrongPath.MODIFY_PHONE);
        Map<String, Object> params = Maps.newHashMap();
        params.put("mobile", mobile);
        params.put("platform", "HUIHUI");
        params.put("userId", userId);
        JSONObject responseJ = JSON.parseObject(HttpUtil.post(url, JSON.toJSONString(params)));
        Boolean success = responseJ.getBoolean("success");
        String message = responseJ.getString("message");
        if (Boolean.FALSE.equals(success)) {
            log.error("modifyMobile向用户中台修改手机失败，userId:{}, mobile:{}, message：{}", userId, mobile, message);
            throw new BusinessException(message);
        }
    }

    /**
     * @description: 通过手机号码查询用户信息
     * @param: params
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject queryUserInfoByMobile(String mobile) {
        String url = StrongAccountProperties.getUrl(StrongPath.USER_INFO);
        Map<String, Object> params = Maps.newHashMap();
        params.put("mobile", mobile);
        String response = HttpUtil.get(url, params);
        return JSON.parseObject(response);
    }

    /**
     * @description: 通过手机号码注册用户信息
     * @param: params
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject registerUserInfoByMobile(String mobile, String name) {
        String url = StrongAccountProperties.getUrl(StrongPath.REGISTER_USER);
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "MOBILE");
        requestJ.put("mobile", mobile);
        requestJ.put("platform", "HUIHUI");
        requestJ.put("password", "");
        if (StringUtils.isNotEmpty(name)) {
            requestJ.put("username", name);
        }
//        log.info("registerUserInfoByMobile url={}, requestJ={}", url, requestJ);
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    public static JSONObject batchRegisterUserInfoByMobile(List<MobileRegisterDTO> dtoList) {
        String url = StrongAccountProperties.getUrl(StrongPath.BATCH_REGISTER_USER);
        List<JSONObject> userList = dtoList.stream().map(dto -> {
            JSONObject userJ = new JSONObject();
            userJ.put("mobile", dto.getMobile());
            userJ.put("password", "");
            if (StringUtils.isNotEmpty(dto.getName())) {
                userJ.put("username", dto.getName());
            }

            return userJ;
        }).collect(Collectors.toList());
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "MOBILE");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("users", userList);
//        log.info("batchRegisterUserInfoByMobile url={}, requestJ={}", url, requestJ);
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    public static JSONObject batchRegisterUserInfoByWxUnionId(List<WxUnionIdRegisterDTO> dtoList) {
        String url = StrongAccountProperties.getUrl(StrongPath.BATCH_REGISTER_USER);
        List<JSONObject> userList = dtoList.stream().map(dto -> {
            JSONObject userJ = new JSONObject();
            JSONObject thirdPartyPlatformAccountJ = new JSONObject();
            thirdPartyPlatformAccountJ.put("account", dto.getWxUnionId());
            thirdPartyPlatformAccountJ.put("platformId", "7001"); // 微信固定为7001
            userJ.put("thirdPartyPlatformAccount", thirdPartyPlatformAccountJ);
            if (MobileUtil.isMobileNum(dto.getPhone())) {
                userJ.put("mobile", dto.getPhone());
            }
            if (StringUtils.isNotEmpty(dto.getName())) {
                userJ.put("username", dto.getName());
            }
            return userJ;
        }).collect(Collectors.toList());
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "WEIXIN");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("users", userList);
//        log.info("batchRegisterUserInfoByWxUnionId url={}, requestJ={}", url, requestJ);
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    public static JSONObject batchRegisterUserInfoByErpId(List<ErpIdRegisterDTO> dtoList) {
        String url = StrongAccountProperties.getUrl(StrongPath.BATCH_REGISTER_USER);
        List<JSONObject> userList = dtoList.stream().map(dto -> {
            JSONObject userJ = new JSONObject();
            JSONObject thirdPartyPlatformAccountJ = new JSONObject();
            thirdPartyPlatformAccountJ.put("account", dto.getErpId());
            thirdPartyPlatformAccountJ.put("platformId", "3001"); // erpId固定为3001
            userJ.put("thirdPartyPlatformAccount", thirdPartyPlatformAccountJ);
            if (StringUtils.isNotEmpty(dto.getName())) {
                userJ.put("username", dto.getName());
            }
            return userJ;
        }).collect(Collectors.toList());
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "WEB");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("password", "");
        requestJ.put("users", userList);
//        log.info("batchRegisterUserInfoByErpId url={}, requestJ={}", url, requestJ);
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    /**
     * @description: 通过erpId查询用户信息
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject queryUserInfoByErpId(String erpId) {
        // 查询用户信息：/strong-account/userManager/userInfo
        String url = StrongAccountProperties.getUrl(StrongPath.USER_INFO);
        Map<String, Object> params = Maps.newHashMap();
        params.put("thirdPlatformAccount", erpId);
        params.put("thirdPlatformId", "3001"); // erpId固定为3001
        String response = HttpUtil.get(url, params);
        return JSON.parseObject(response);
    }

    /**
     * @description: 通过erpId注册用户信息
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject registerUserInfoByErpId(String erpId, String name) {
        // 其他平台注册用户:/strong-account/register/internal
        String url = StrongAccountProperties.getUrl(StrongPath.REGISTER_USER);
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "WEB");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("password", "");
        JSONObject thirdPartyPlatformAccountJ = new JSONObject();
        thirdPartyPlatformAccountJ.put("account", erpId);
        thirdPartyPlatformAccountJ.put("platformId", "3001"); // erpId固定为3001
        requestJ.put("thirdPartyPlatformAccount", thirdPartyPlatformAccountJ);
        if (StringUtils.isNotEmpty(name)) {
            requestJ.put("username", name);
        }
//        log.info("registerUserInfoByErpId url={}, requestJ={}", url, requestJ);
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    /**
     * @description: 通过微信unionId查询用户信息
     * @param: params
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject queryUserInfoByAliPayId(String mobile, String aliPayId) {
        String url = StrongAccountProperties.getUrl(StrongPath.USER_INFO);
        Map<String, Object> params = Maps.newHashMap();
        if (MobileUtil.isMobileNum(mobile)) {
            params.put("mobile", mobile);
        }
        params.put("thirdPlatformAccount", aliPayId);
        params.put("thirdPlatformId", "7003"); // 支付宝固定为7003
        String response = HttpUtil.get(url, params);
        return JSON.parseObject(response);
    }

    /**
     * @description: 通过微信unionId查询用户信息
     * @param: params
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject queryUserInfoByWxUnionId(String mobile, String wxUnionId) {
        String url = StrongAccountProperties.getUrl(StrongPath.USER_INFO);
        Map<String, Object> params = Maps.newHashMap();
        if (MobileUtil.isMobileNum(mobile)) {
            params.put("mobile", mobile);
        }
        params.put("thirdPlatformAccount", wxUnionId);
        params.put("thirdPlatformId", "7001"); // 微信固定为7001
        String response = HttpUtil.get(url, params);
        return JSON.parseObject(response);
    }

    /**
     * @description: 通过微信unionId注册用户信息
     * @param: params
     * @author: Mars
     * @date: 2021/8/30 14:00
     */
    public static JSONObject registerUserInfoByWxUnionId(WxUnionIdRegisterDTO dto) {
        String url = StrongAccountProperties.getUrl(StrongPath.REGISTER_USER);
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "WEIXIN");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("password", "");
        JSONObject thirdPartyPlatformAccountJ = new JSONObject();
        thirdPartyPlatformAccountJ.put("account", dto.getWxUnionId());
        thirdPartyPlatformAccountJ.put("platformId", "7001"); // 微信固定为7001
        requestJ.put("thirdPartyPlatformAccount", thirdPartyPlatformAccountJ);
        if (MobileUtil.isMobileNum(dto.getPhone())) {
            requestJ.put("mobile", dto.getPhone());
        }
        if (StringUtils.isNotEmpty(dto.getName())) {
            requestJ.put("username", dto.getName());
        }
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    public static JSONObject registerUserInfoByWxUnionIdAndMobile(String wxUnionId, String mobile, String name) {
        String url = StrongAccountProperties.getUrl(StrongPath.REGISTER_USER);
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "WEIXIN");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("mobile", mobile);
        requestJ.put("password", "");
        JSONObject thirdPartyPlatformAccountJ = new JSONObject();
        thirdPartyPlatformAccountJ.put("account", wxUnionId);
        thirdPartyPlatformAccountJ.put("platformId", "7001"); // 微信固定为7001
        requestJ.put("thirdPartyPlatformAccount", thirdPartyPlatformAccountJ);
        if (StringUtils.isNotEmpty(name)) {
            requestJ.put("username", name);
        }
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

    public static JSONObject registerUserInfoByAliPayIdAndMobile(String aliPayId, String mobile, String name) {
        String url = StrongAccountProperties.getUrl(StrongPath.REGISTER_USER);
        JSONObject requestJ = new JSONObject();
        requestJ.put("deviceTypeCode", "UNKNOWN");
        requestJ.put("platform", "HUIHUI");
        requestJ.put("mobile", mobile);
        requestJ.put("password", "");
        JSONObject thirdPartyPlatformAccountJ = new JSONObject();
        thirdPartyPlatformAccountJ.put("account", aliPayId);
        thirdPartyPlatformAccountJ.put("platformId", "7003"); // 支付宝固定为7003
        requestJ.put("thirdPartyPlatformAccount", thirdPartyPlatformAccountJ);
        if (StringUtils.isNotEmpty(name)) {
            requestJ.put("username", name);
        }
        String response = HttpUtil.post(url, requestJ.toJSONString());
        return JSON.parseObject(response);
    }

}
