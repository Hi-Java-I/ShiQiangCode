package com.naiterui.ehp.bs.patient.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.netty.handler.codec.http.HttpUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.patient.vo.responseparam.AccessTokenParam;
import com.naiterui.ehp.bs.patient.vo.responseparam.WxUserParam;

/**
 * 微信用户工具类
 *
 * @author chenlin
 * @since 1.0.0
 */
public class WeixinUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeixinUtil.class);
    private static final String ACCESS_TOKEN_URL = ConfigKeyUtil.getString("wx.login.access.token.url");
    private static final String USER_INFO_URL = ConfigKeyUtil.getString("wx.login.user.info.url");


    /**
     * 微信开放文档 用户管理 -> 获取用户基本信息（UnionID机制） -> 批量获取用户基本信息
     * 文档链接：https://developers.weixin.qq.com/doc/offiaccount/User_Management/Get_users_basic_information_UnionID.html#UinonId
     */
    private static final String wxUnionIdUrl = "https://api.weixin.qq.com/cgi-bin/user/info?access_token=";

    /**
     * 根据微信预授权获取accessToken
     * WeixinUtil.getAccessToken()
     *
     * @param accessCode
     *
     * @return
     *
     * @Author chenlin
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    // https://api.weixin.qq.com/sns/oauth2/access_token?appid=APPID&secret=SECRET&code=CODE&grant_type=authorization_code
    public static AccessTokenParam getAccessToken(String accessCode) {
        String linkUrl = String.format(ACCESS_TOKEN_URL, new Object[]{ accessCode });
        LOGGER.info("==send accessToekn request to weixin,linkUrl is {}", linkUrl);
        //String resp = HttpRequestUtils.doGet(linkUrl);
        String resp = RpcHttpUtils.syncCallGet(linkUrl).getData();
        LOGGER.info("==send accessToekn request to weixin,return is {}", resp);
        AccessTokenParam param = new AccessTokenParam();
        try {
            JsonNode node = JacksonMapper.toNode(resp);
            JsonNode errorCode = node.get("errcode");
            if (errorCode != null) {
                return param;
            }
            param.setAccessToken(node.get("access_token").asText());
            param.setExpiresIn(node.get("expires_in").asInt());
            param.setOpenid(node.get("refresh_token").asText());
            param.setRefreshToken(node.get("openid").asText());
            param.setScope(node.get("scope").asText());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return param;
    }

    /**
     * 根据accessToken获取微信用户的基本信息
     * WeixinUtil.getWeixinInfo()
     *
     * @param accessToken
     * @param openId
     *
     * @return
     *
     * @Author chenlin
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    // https://api.weixin.qq.com/sns/userinfo?access_token=ACCESS_TOKEN&openid=OPENID
    public static WxUserParam getWeixinInfo(String accessToken, String openId) {
        String linkUrl = String.format(USER_INFO_URL, new Object[]{ accessToken, openId });
        LOGGER.info("==send uesrInfo request to weixin,linkUrl is {}", linkUrl);
        //String resp = HttpRequestUtils.doGet(linkUrl);
        String resp = RpcHttpUtils.syncCallGet(linkUrl).getData();
        LOGGER.info("==send uesrInfo request to weixin,return is {}", resp);
        WxUserParam param = new WxUserParam();
        try {
            JsonNode node = JacksonMapper.toNode(resp);
            JsonNode errorCode = node.get("errcode");
            if (errorCode != null) {
                return param;
            }
            param.setOpenid(node.get("openid").asText());
            param.setNickname(node.get("nickname").asText());
            param.setSex(node.get("sex").asInt());
            param.setProvince(node.get("province").asText());
            param.setCity(node.get("city").asText());
            param.setCountry(node.get("country").asText());
            param.setHeadimgurl(node.get("headimgurl").asText());
            param.setUnionid(node.get("unionid").asText());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return param;
    }



//    public static String getUnionId(String accessToken, String openId){
//        String linkUrl = String.format(wxUnionIdUrl, new Object[]{ accessToken, openId });
//        LOGGER.info("==send uesrInfo request to weixin,linkUrl is {}", linkUrl);
//        String resp = RpcHttpUtils.syncCallGet(linkUrl).getData();
//        LOGGER.info("==send uesrInfo request to weixin,return is {}", resp);
//
//
//        JSONObject jsonObject = JSON.parseObject(resp);
//
//    }

}
