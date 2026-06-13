/**
 *
 */
package com.naiterui.ehp.bs.doctor.utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.vo.EasemobAuthTokenVO;

/**
 * 环信客服助手工具类
 * DOC: http://api-docs.easemob.com/
 * @author guoyongxiang
 * @since 1.0.0
 */
public class EasemobApiUtils {

    private static Logger LOGGER = LoggerFactory.getLogger(EasemobApiUtils.class);

    private static final String METHOD_POST = "post";
    private static final String METHOD_PUT = "put";

    private static final String BASE_URL = ConfigUtil.getString("easemob.server.baseUrl");
    public static final String ORG_NAME = ConfigUtil.getString("easemob.orgName");
    public static final String APP_NAME_DRSTRONG = ConfigUtil.getString("easemob.appName.DRSTRONG");
    private static final String CLIENT_ID_DRSTRONG = ConfigUtil.getString("easemob.clientId.DRSTRONG");
    private static final String CLIENT_SECRET_DRSTRONG = ConfigUtil.getString("easemob.secret.DRSTRONG");

    private static final String ERR_MSG_USER_EXIST = "duplicate_unique_property_exists";

    private static final String API_URI_TOKEN = "/token";
    private static final String API_URI_USER = "/users";

    private static EasemobAuthTokenVO authToken;
    private static Long expiredAt = -1L;

    /**
     * 获取环信服务地址
     * EasemobUtils.getServerUrl()
     * @Author guoyongxiang
     * @Date 2017年2月20日
     * @since 1.0.0
     * @return
     */
    private static String getServerUrl() {
        return BASE_URL + "/" + ORG_NAME + "/" + APP_NAME_DRSTRONG;
    }

    /**
     * 获取auth token
     * EasemobApiUtils.requestToken()
     * @Author guoyongxiang
     * @Date 2017年2月21日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     */
    private static EasemobAuthTokenVO requestToken() throws BusinessException {
        LOGGER.debug("===========request access token start.===========");

        String url = getServerUrl() + API_URI_TOKEN;

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("grant_type", "client_credentials");
        paramMap.put("client_id", CLIENT_ID_DRSTRONG);
        paramMap.put("client_secret", CLIENT_SECRET_DRSTRONG);
        LOGGER.debug("Get token.URL:{} ,param:{}.", url, paramMap);
        HttpVO vo = sendRequest(METHOD_POST, url, null, paramMap);
        LOGGER.debug(vo.toString());

        if (vo.getStatus() != 200) {
            throw new BusinessException(ExceptionCodes.HTTP_ERROR);
        }
        JsonNode node = toNode(vo.getData());
        String accessToken = node.get("access_token").textValue();
        Long expiresIn = node.get("expires_in").asLong(0) * 1000;
        String application = node.get("application").textValue();

        expiredAt = System.currentTimeMillis() + expiresIn;

        LOGGER.debug("new token:{}", accessToken);
        LOGGER.debug("new token expiredAt:{}", expiredAt);

        LOGGER.debug("===========request access token end.===========");
        return new EasemobAuthTokenVO(accessToken, application);

    }

    /**
     * 获取accessToken
     * EasemobApiUtils.getAccessToken()
     * @Author guoyongxiang
     * @Date 2017年2月21日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     */
    private static String getAccessToken() throws BusinessException {
        if (authToken == null || isExpired()) {
            authToken = requestToken();
        }
        return authToken.getAccessToken();
    }

    public static Boolean isExpired() {
        return System.currentTimeMillis() > expiredAt;
    }

    /**
     * 创建环信用户
     * EasemobApiUtils.createUser()
     * @Author guoyongxiang
     * @Date 2017年2月21日
     * @since 1.0.0
     * @param username
     * @param password
     * @return
     * @throws BusinessException
     */
    public static String createUser(String username, String password) throws BusinessException {
        String url = getServerUrl() + API_URI_USER;
        Map<String, String> header = getAuthTokenHeader();

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("username", username);
        paramMap.put("password", password);
        HttpVO vo = sendRequest(METHOD_POST, url, header, paramMap);

        JsonNode node = toNode(vo.getData());
        if (vo.getStatus() == 400) {
            String error = node.get("error").textValue();
            // 注册失败
            if (ERR_MSG_USER_EXIST.equals(error)) {
                throw new BusinessException(ExceptionCodes.REGIST_YES);
            } else {
                LOGGER.warn("注册失败,status:{}, msg:{} , username:{}", vo.getStatus(), error, username);
                throw new BusinessException(ExceptionCodes.FAILED, error);
            }
        } else if (vo.getStatus() != 200) {
            LOGGER.warn("注册失败,status:{}, msg:{} ,username:{}", vo.getStatus(), vo.getData(), username);
            throw new BusinessException(ExceptionCodes.FAILED, vo.getData());
        }
        String uuid = node.get("entities").get(0).get("uuid").textValue();
        return uuid;
    }

    /**
     * 重置环信用户密码
     * EasemobApiUtils.resetPassword()
     * @Author guoyongxiang
     * @Date 2017年2月21日
     * @since 1.0.0
     * @param username
     * @param newpassword
     * @return
     * @throws BusinessException
     */
    public static void resetPassword(String username, String newpassword) throws BusinessException {
        String url = getServerUrl() + API_URI_USER + "/" + username + "/password";
        Map<String, String> header = getAuthTokenHeader();

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("newpassword", newpassword);
        HttpVO vo = sendRequest(METHOD_PUT, url, header, paramMap);

        if (vo.getStatus() == 404) {
            LOGGER.warn("重置密码失败-用户不存在,status:{}, msg:{} ,username:{}", vo.getStatus(), vo.getData(), username);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        } else if (vo.getStatus() != 200) {
            LOGGER.warn("重置密码失败,status:{}, msg:{} ,username:{}", vo.getStatus(), vo.getData(), username);
            throw new BusinessException(ExceptionCodes.FAILED, vo.getData());
        }
    }

    /**
     * 获取auth token
     * EasemobApiUtils.getAuthTokenHeader()
     * @Author guoyongxiang
     * @Date 2017年2月21日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     */
    private static Map<String, String> getAuthTokenHeader() throws BusinessException {
        String token = getAccessToken();

        Map<String, String> header = new HashMap<>();
        header.put("Authorization", "Bearer " + token);
        return header;
    }

    private static HttpVO sendRequest(String method, String url, Map<String, String> header, Map<String, String> paramMap)
            throws BusinessException {
        String params = "";
        try {
            params = JacksonMapper.toJson(paramMap);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, e);
        }

        HttpVO vo = null;
        switch (method) {
            case METHOD_POST:
                vo = HttpClientUtil.doPost(url, header, params);
                break;
            case METHOD_PUT:
                vo = HttpClientUtil.doPut(url, header, params);
                break;
            default:
                throw new UnsupportedOperationException("unsupported method for " + method);
        }
        if (vo == null) {
            LOGGER.debug("connect err. url:{}", url);
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        LOGGER.debug("request success. status:{}, data:{}", vo.getStatus(), vo.getData());
        return vo;
    }

    private static JsonNode toNode(String obj) {
        JsonNode node = null;
        try {
            node = JacksonMapper.toNode(obj);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return node;
    }
}
