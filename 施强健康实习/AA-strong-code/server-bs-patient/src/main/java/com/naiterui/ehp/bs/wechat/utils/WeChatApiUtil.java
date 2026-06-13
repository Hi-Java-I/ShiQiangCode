package com.naiterui.ehp.bs.wechat.utils;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.SymbolEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.mq.BaseMessage;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.ScheduleUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.event.EventUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.RestHttpUtil;
import com.naiterui.ehp.bs.patient.constants.MessageMqConstant;
import com.naiterui.ehp.bs.patient.handler.data.BizConfigEvent;
import com.naiterui.ehp.bs.patient.service.IRocketMQService;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.dto.mq.MessageRequest;
import com.naiterui.ehp.bs.wechat.cache.DuplicateMessageChecker;
import com.naiterui.ehp.bs.wechat.constants.WeChatCache;
import com.naiterui.ehp.bs.wechat.protocol.msg.IPoster;
import com.naiterui.ehp.bs.wechat.protocol.msg.custom.CustomMsg;
import com.naiterui.ehp.bs.wechat.protocol.msg.template.TemplateMsg;
import com.naiterui.ehp.bs.wechat.protocol.params.CodeActionInfo;
import com.naiterui.ehp.bs.wechat.protocol.result.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 微信接口封装工具
 *
 * @author zhoupeipei
 * @date 2019-06-12 13:54
 * @since 1.0.0
 */
@Component
@Slf4j
public class WeChatApiUtil {

    private static String alarmTopic;
    @Value("${rocketmq.alarm.topic}")
    public void setAlarmTopic(String alarmTopic){
        WeChatApiUtil.alarmTopic = alarmTopic;
    }

    private static Boolean weChatStableAccessToken;

    @Value("${weChat.stable.accessToken:true}")
    private void setWeChatStableAccessToken(Boolean weChatStableAccessToken) {
        WeChatApiUtil.weChatStableAccessToken = weChatStableAccessToken;
    }


    private static IRocketMQService rocketMQService;
    @Autowired
    public void setRocketMQService(IRocketMQService rocketMQService){
        WeChatApiUtil.rocketMQService = rocketMQService;
    }

    private static DuplicateMessageChecker duplicateMessageChecker;

    @Autowired
    public void setDuplicateMessageChecker(DuplicateMessageChecker duplicateMessageChecker){
        WeChatApiUtil.duplicateMessageChecker = duplicateMessageChecker;
    }

    /**
     * 微信参数拼接分隔符
     */
    public static final String WX_DEFAULT_PARAM_SPLIT = "0AZ0";

    private static final Logger LOGGER = LoggerFactory.getLogger(WeChatApiUtil.class);
    /**
     * client_credential
     */
    private static final String GRANT_TYPE_CLIENT_CREDENTIAL = "client_credential";
    /**
     * authorization_code
     */
    private static final String GRANT_TYPE_AUTHORIZATION_CODE = "authorization_code";

    /**
     * web页面授权方式--无需用户授权【静默】
     */
    private static final String WECHAT_WEB_AUTHORIZE_BASE = "snsapi_base";
    /**
     * web页面授权方式--用户授权
     */
    private static final String WECHAT_WEB_AUTHORIZE_USERINFO = "snsapi_userinfo";

    /**
     * 微信获取accessToken接口地址
     */
    private static final String WECHAT_URL_FOR_ACCESS_TOKEN = "https://api.weixin.qq.com/cgi-bin/token?";

    /**
     * 微信获取accessToken接口地址
     */
    private static final String WECHAT_URL_FOR_ACCESS_STABLE_TOKEN = "https://api.weixin.qq.com/cgi-bin/stable_token?";

    /**
     * 获取公众号粉丝信息
     */
    private static final String WECHT_URL_FOR_PA_USER = "https://api.weixin.qq.com/cgi-bin/user/info";
    /**
     * 获取公众号带参数二维码接口地址
     */
    private static final String WECHAT_PA_QRCODE_URL = "https://api.weixin.qq.com/cgi-bin/qrcode/create?access_token=";
    /**
     * 公众号模板消息发送地址
     */
    private static final String WECHAT_PA_MSG_TEMPLATE_URL = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=";
    /**
     * 公众号客服消息发送通知
     */
    private static final String WECHAT_PA_MSG_CUSTOM_URL = "https://api.weixin.qq.com/cgi-bin/message/custom/send?access_token=";
    /**
     * 用tiket展示二维码url地址
     */
    public static final String WECHAT_SHOW_QRCODE_URL = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=";
    /**
     * 获取微信永久素材详情接口地址
     */
    private static final String WECHAT_MEDIA_DETAIL_URL = "https://api.weixin.qq.com/cgi-bin/material/get_material?access_token=";

    /**
     * 临时素材下载地址，get(https,注意：视频下载需http)
     */
    private static final String WECHAT_TEMP_MEDIA_DOWNLOAD_URL = "https://api.weixin.qq.com/cgi-bin/media/get?access_token=%s&media_id=%s";
    /**
     * 临时素材上传地址，post/form（https）
     */
    private static final String WECHAT_TEMP_MEDIA_UPLOAD_URL = "https://api.weixin.qq.com/cgi-bin/media/upload?access_token=%s&type=%s";

    /**
     * 永久素材上传地址，post/form（https）
     */
    private static final String WECHAT_PERMANENT_MEDIA_UPLOAD_URL = "https://api.weixin.qq.com/cgi-bin/material/add_material?access_token=%s&type=%s";
    /**
     * web页面授权
     */
    private static final String WECHAT_WEB_AUTHORIZE = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=%s&redirect_uri=%s&response_type=code&scope=%s&state=%s#wechat_redirect";

    /**
     * web页面授权-获取用户accesstoken
     */
    private static final String AUTHORIZE_CODE_ACCESSTOKEN = "https://api.weixin.qq.com/sns/oauth2/access_token?";
    /**
     * web页面授权-检测用户accesstoken是否有效
     */
    private static final String AUTHORIZE_ACCESSTOKEN_AUTH = "https://api.weixin.qq.com/sns/auth?";
    /**
     * web页面授权-刷新用户accesstoken
     */
    public static final String AUTHORIZE_RFRESH_ACCESSTOKEN = "https://api.weixin.qq.com/sns/oauth2/refresh_token?";
    /**
     * web页面授权-获取用户授权信息
     */
    public static final String AUTHORIZE_USERINFO = "https://api.weixin.qq.com/sns/userinfo?";

    /**
     * 获取jsticket
     */
    public static final String JSAPI_TICKET_URL = "https://api.weixin.qq.com/cgi-bin/ticket/getticket?access_token=%s&type=jsapi";

    /**
     * accesstoken定时刷新回调地址
     */
    private static final String ACCESS_TOKEN_REFRESH_URL = ConfigUtil.getString("wechat.access.token.refresh");

    /**
     * accesstoken 自动刷新周期  110分钟，提前4分钟刷新
     */
    private static final int ACCESS_TOKEN_REFRESH_UNIT = 111;
    private static final int WECHAT_API_RETRY_MAX = 2;

    /**
     * @Description: 从微信获取AccessToken，并放入缓存，更新刷新任务，正常情况下，1小时50分钟执行一次，为避免并发调度导致AccessToken混乱，加锁
     * @Author: zhoupeipei
     * @Date： 2019/1/30
     */
    public static String refreshAccessToken(String appId, String secret, Boolean forceRefresh) {
        String accessToken = "";
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("appid", appId);
        paramMap.put("secret", secret);
        paramMap.put("grant_type", GRANT_TYPE_CLIENT_CREDENTIAL);
        String url = WECHAT_URL_FOR_ACCESS_TOKEN;
        ResponseEntity<AccessToken> responseEntity = null;
        if (weChatStableAccessToken) {
            log.info("使用稳定版获取获取AccessToken");
            url = WECHAT_URL_FOR_ACCESS_STABLE_TOKEN;
            paramMap.put("force_refresh", forceRefresh);
            String body = StrUtil.EMPTY;
            try {
                body = JacksonMapper.toJson(paramMap);
            } catch (Exception e) {
                LOGGER.error("Json转换异常：{}", e);
                return body;
            }
            responseEntity = RestHttpUtil.post().url(url).body(body).execute(new ParameterizedTypeReference<AccessToken>() {
            });
        } else {
            log.info("使用基础版获取获取AccessToken");
            responseEntity = RestHttpUtil.get().url(url).paramMap(paramMap).execute(new ParameterizedTypeReference<AccessToken>() {
            });
        }
        if (responseEntity == null) {
            log.error("获取AccessToken失败，responseEntity为空");
            return accessToken;
        }
        AccessToken accessTokenResult = responseEntity.getBody();
        LOGGER.info("获取AccessToken，结果：{}", accessTokenResult);
        accessToken = accessTokenResult.getAccessToken();
        if (StringUtils.isBlank(accessToken)) {
            LOGGER.error("获取AccessToken失败，结果：{}", accessTokenResult);
            sendAccessTokenFailMqMessage(accessTokenResult);
            return accessToken;
        }
        //新token放入缓存
        //微信AccessToken有效期2小时,缓存1小时55分，提前失效，微信会保证新旧token5分钟内可共同使用
        RedisUtil.valueOps().setString(WeChatCache.accessTokenKey(appId), accessToken, WeChatCache.ACCESS_TOKEN_CACHE_TIME);

        // 添加定时任务，1小时51分后刷新缓存，先调任务删除接口，再添加新的调度
        Date refreshTime = DateUtil.addMinutes(new Date(), ACCESS_TOKEN_REFRESH_UNIT);
        //DateUtil.plus(new Date(), ACCESS_TOKEN_REFRESH_UNIT, ChronoUnit.MINUTES);
        String refreshTimeStr = DateUtil.formatDate(refreshTime, DateUtil.CRON_TIME_FORMAT);
        Map<String, String> scheduleParam = new HashMap<>();
        //scheduleParam.put("type", weChatType);
        try {
            //先删除未执行的刷新任务
            ScheduleUtils.removeCustomerTask(ConfigUtil.getString(PatientConstant.TASK_SCHEDULE_HOST), ScheduleUtils.TASK_TYPE_ACCESS_TOKEN, appId);
            //添加新的刷新任务
            ScheduleUtils.addCustomerTask(ConfigUtil.getString(PatientConstant.TASK_SCHEDULE_HOST), refreshTimeStr,
                    ScheduleUtils.TASK_TYPE_ACCESS_TOKEN, appId, ACCESS_TOKEN_REFRESH_URL + appId, scheduleParam);
        } catch (Exception e) {
            LOGGER.error("accessToken刷新任务添加失败，errmsg={}", e);
        }

        return accessToken;
    }

    /**
     * 从微信获取AccessToken失败时发送mq消息到微信提醒
     * */
    public static void sendAccessTokenFailMqMessage(AccessToken accessTokenResult) {
        try {
            MessageRequest messageRequest = new MessageRequest();
            BaseMessage baseMessage = new BaseMessage();
            String messageContent = String.format("patient服务 " + SymbolEnum.ASTERISK.getSymbol() +
                            " 刷新accessToken失败 " + SymbolEnum.ASTERISK.getSymbol() +
                            " %s " + SymbolEnum.ASTERISK.getSymbol() +
                            " %s " + SymbolEnum.ASTERISK.getSymbol() +
                            " %s " + SymbolEnum.ASTERISK.getSymbol(),
                    DateUtil.getCurrentFormatDateTime(),
                    JSON.toJSONString(accessTokenResult),
                    YesNoEnum.NO.getValue());
            baseMessage.setContent(messageContent);
            messageRequest.setTopic(alarmTopic)
                    .setTag(MessageMqConstant.TAGID_MESSAGE_SYSTEM_ALARM_CRON)
                    .setMessage(baseMessage);
            log.info("====== 消息主体 : {}", messageRequest);
            rocketMQService.sendMessage(messageRequest);
        } catch (Exception e) {
            log.error("AccessToken监控消息发送失败", e);
        }

    }

    /**
     * jsapi_ticket
     * <p>
     * 生成签名之前必须先了解一下jsapi_ticket，jsapi_ticket是公众号用于调用微信JS接口的临时票据。正常情况下，jsapi_ticket的有效期为7200秒，通过access_token来获取。</p>
     * 由于获取jsapi_ticket的api调用次数非常有限，频繁刷新jsapi_ticket会导致api调用受限，影响自身业务，开发者必须在自己的服务全局缓存jsapi_ticket 。
     * </p>
     * 文档：https://mp.weixin.qq.com/wiki?t=resource/res_main&id=mp1421141115
     *
     * @param accessToken
     *
     * @return
     */
    public static JsTicket getTicket(String accessToken) {
        ResponseEntity<JsTicket> responseEntity =
                RestHttpUtil.get().url(String.format(JSAPI_TICKET_URL, accessToken)).execute(new ParameterizedTypeReference<JsTicket>() {
                });
        if (responseEntity.getBody() != null) {
            return (JsTicket) responseEntity.getBody();
        }
        return new JsTicket();
    }

    public static UserInfo getPaUserInfo(String accessToken, String openId) {
        UserInfo userInfo = new UserInfo();
        if (StringUtils.isBlank(accessToken)) {
            return userInfo;
        }
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("access_token", accessToken);
        paramMap.put("openid", openId);
        paramMap.put("lang", "zh_CN");
        ResponseEntity<UserInfo> responseEntity = RestHttpUtil.get()
                                                              .url(WECHT_URL_FOR_PA_USER)
                                                              .paramMap(paramMap)
                                                              .execute(new ParameterizedTypeReference<UserInfo>() {
                                                              });
        LOGGER.info("获取粉丝信息结果:{}", responseEntity.getBody());
        return responseEntity.getBody();
    }

    public static TempMediaUpResult tempMediaUpload(String accessToken, FileSystemResource file, String type) {
        String url = String.format(WECHAT_TEMP_MEDIA_UPLOAD_URL, accessToken, type);
        Map<String, FileSystemResource> map = new HashMap<>();
        map.put("media", file);
        ResponseEntity<TempMediaUpResult> responseEntity = RestHttpUtil.post()
                                                                       .url(url)
                                                                       .paramMap(map)
                                                                       .execute(new ParameterizedTypeReference<TempMediaUpResult>() {
                                                                       });
        LOGGER.info("多媒体上传结果,{}", responseEntity.getBody());
        return responseEntity.getBody();
    }

    /**
     * 微信上传素材，填充图片类型表单的请求头
     */
    private static void fillImageFormHeaderHttpUrlConnection(HttpURLConnection con, String boundary) throws Exception {
        // 以Post方式提交表单，默认get方式
        con.setRequestMethod("POST");
        con.setDoInput(true);
        con.setDoOutput(true);
        // post方式不能使用缓存
        con.setUseCaches(false);
        // 设置请求头信息
        con.setRequestProperty("Connection", "Keep-Alive");
        con.setRequestProperty("Charset", "UTF-8");
        con.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
    }

    /**
     * 微信上传素材，填充图片表单
     */
    private static void fillImageFormHttpUrlConnection(String urlPath, HttpURLConnection con, String boundary) throws Exception {
        String fileName = urlPath.substring(urlPath.lastIndexOf("/") + 1) + IdUtil.simpleUUID() + ".jpg";
        //根据网络路径获取图片
        final URL mediaUrl = new URL(urlPath);
        HttpURLConnection meidaConn = (HttpURLConnection) mediaUrl.openConnection();
        meidaConn.connect();
        DataInputStream in = new DataInputStream(meidaConn.getInputStream());

        // 微信上传素材，表单格式
        // 请求正文信息：
        StringBuilder sb = new StringBuilder();
        // 必须多两道线
        sb.append("--");
        sb.append(boundary);
        sb.append("\r\n");
        sb.append("Content-Disposition: form-data;name=\"media\";filename=\"").append(fileName).append("\"\r\n");
        sb.append("Content-Type:application/octet-stream\r\n\r\n");
        byte[] head = sb.toString().getBytes(StandardCharsets.UTF_8);
        // 获得输出流
        OutputStream out = new DataOutputStream(con.getOutputStream());
        // 输出表头
        out.write(head);

        // 文件正文部分
        // 把文件已流文件的方式 推入到url中
        int bytes = 0;
        byte[] bufferOut = new byte[1024];
        while ((bytes = in.read(bufferOut)) != -1) {
            out.write(bufferOut, 0, bytes);
        }
        in.close();
        // 结尾部分
        // 定义最后数据分隔线
        byte[] foot = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
        out.write(foot);
        out.flush();
        out.close();
        meidaConn.disconnect();
    }

    /**
     * 微信上传素材相应，获取media_id
     */
    private static JSONObject getResultByHttpUrlConnection(HttpURLConnection con) throws IOException {
        StringBuilder buffer = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
            // 定义BufferedReader输入流来读取URL的响应
            String line = null;
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new IOException("数据读取异常");
        }
        return JSON.parseObject(buffer.toString());
    }

    private static String imageMediaUploadByUrl(String urlPath, String url) throws Exception{
        //微信上传图片素材
        URL urlObj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) urlObj.openConnection();
        // 设置请求头和边界
        String boundary = "----------" + System.currentTimeMillis();
        fillImageFormHeaderHttpUrlConnection(con, boundary);
        //设置图片表单数据
        fillImageFormHttpUrlConnection(urlPath, con, boundary);

        //微信上传素材响应
        JSONObject responseEntity = getResultByHttpUrlConnection(con);
        LOGGER.info("多媒体上传结果,{}", responseEntity);
        return responseEntity.getString("media_id");
    }

    /**
     * 临时图片素材上传
     */
    public static String tempMediaUploadByUrl(String accessToken, String urlPath, String type) throws Exception {
        String url = String.format(WECHAT_TEMP_MEDIA_UPLOAD_URL, accessToken, type);
        return imageMediaUploadByUrl(urlPath, url);
    }

    /**
     * 永久图片素材上传
     */
    public static String permanentMediaUploadByUrl(String accessToken, String urlPath, String type) throws Exception {
        String url = String.format(WECHAT_PERMANENT_MEDIA_UPLOAD_URL, accessToken, type);
        return imageMediaUploadByUrl(urlPath, url);
    }

    public static byte[] tempMediaDownload(String accessToken, String mediaId) {
        String url = String.format(WECHAT_TEMP_MEDIA_DOWNLOAD_URL, accessToken, mediaId);
        ResponseEntity<byte[]> responseEntity = RestHttpUtil.get()
                                                            .url(url)
                                                            .execute(new ParameterizedTypeReference<byte[]>() {
                                                            });
        return responseEntity.getBody();
    }

    public static MediaVideo tempVideoDownloadUrl(String accessToken, String mediaId) {
        String url = String.format(WECHAT_TEMP_MEDIA_DOWNLOAD_URL, accessToken, mediaId);
        ResponseEntity<MediaVideo> responseEntity = RestHttpUtil.get()
                                                                .url(url)
                                                                .execute(new ParameterizedTypeReference<MediaVideo>() {
                                                                });
        return responseEntity.getBody();
    }

    public static MediaNews getNewsDetail(String accessToken, String mediaId) {
        String url = WECHAT_MEDIA_DETAIL_URL + accessToken;
        Map<String, String> map = new HashMap<>();
        map.put("media_id", mediaId);
        String body = "";
        try {
            body = JacksonMapper.toJson(map);
        } catch (Exception e) {
            LOGGER.error("Json转换异常：", e);
        }

        ResponseEntity<MediaNews> responseEntity = RestHttpUtil.post()
                                                               .url(url)
                                                               .body(body)
                                                               .execute(new ParameterizedTypeReference<MediaNews>() {
                                                               });
        if (responseEntity.getBody() != null) {
            return (MediaNews) responseEntity.getBody();
        } else {
            return null;
        }
    }


    /**
     * 发送客服消息
     *
     * @param accessToken
     * @param msg
     */
    public static void sendCustomMsg(String accessToken, CustomMsg msg) {
        String messageId = MD5.create().digestHex(JSON.toJSONString(msg));
        if (duplicateMessageChecker.isDuplicate(messageId)) {
            log.warn("Duplicate message detected: {}", msg);
            return;
        }

        String url = WECHAT_PA_MSG_CUSTOM_URL + accessToken;
        String result = postWeChat(url, msg);

        //特殊异常处理，新逻辑：连续推送20条客服消息,若期间客户无回复，则客服消息失活
        //{"errcode":45047,"errmsg":"out of response count limit hint: [pTQQOA0501ge25]"}
        if (StringUtils.contains(result, "\"errcode\":45047")) {
            EventUtil.publishEvent(new BizConfigEvent(msg.getToUser(), result, BizConfigEvent.BIZ_CONFIG_WXMSG_LIMIT));
        }
    }

    /**
     * 发送模板消息
     *
     * @param accessToken
     * @param msg
     */
    public static void sendTemplateMsg(String accessToken, TemplateMsg msg, String label) {
        String messageId = MD5.create().digestHex(JSON.toJSONString(msg) + label);
        if (duplicateMessageChecker.isDuplicate(messageId)) {
            log.warn("Duplicate message detected: {}", msg);
            return;
        }

        String url = WECHAT_PA_MSG_TEMPLATE_URL + accessToken;
        String result = postWeChat(url, msg);
        LOGGER.info("推送模板消息结果，{}", result);
    }

    /**
     * @Description: 获取字符串参数类型的永久二维码
     * @Author: zhoupeipei
     * @Date： 2019/1/28
     */
    public static QrCodeResult getQrCodeStr(@NotNull String accessToken, @NotNull String actionName, @NotNull CodeActionInfo.Scene scene) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("action_name", actionName);
        paramMap.put("action_info", new CodeActionInfo(scene));
        try {
            String body = JacksonMapper.toJson(paramMap);
            return getQrCode(accessToken, body);
        } catch (Exception e) {
            LOGGER.error("Json转换异常：{}", e);
            QrCodeResult result = new QrCodeResult();
            result.setErrmsg(e.getMessage());
            return result;
        }
    }

    public static QrCodeResult getQrCodeStrV2(@NotNull String accessToken, @NotNull String actionName, @NotNull CodeActionInfo.Scene scene) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("action_name", actionName);
        paramMap.put("action_info", new CodeActionInfo(scene));

        if ("QR_STR_SCENE".equalsIgnoreCase(actionName)) {
            paramMap.put("expire_seconds", 2592000);

        }
        try {
            String body = JacksonMapper.toJson(paramMap);
            QrCodeResult qrCode = getQrCode(accessToken, body);

            if ("QR_STR_SCENE".equalsIgnoreCase(actionName)) {
                log.info("QRCODE-获取临时二维码 scene:{}, url:{}", JSON.toJSONString(scene), JSON.toJSONString(qrCode));
                RedisUtil.valueOps().set(String.format("QRCODE:%s", scene.getSceneStr()), Optional.ofNullable(qrCode).map(QrCodeResult::getUrl).orElse(StringUtils.EMPTY), 60*60*24*60);
            }
            return qrCode;
        } catch (Exception e) {
            LOGGER.error("Json转换异常：{}", e);
            QrCodeResult result = new QrCodeResult();
            result.setErrmsg(e.getMessage());
            return result;
        }
    }

    /**
     * 获取微信web授权地址
     *
     * @param appid       公众号appid
     * @param redirectUrl 授权页面全路径（不含参数）
     * @param silent      是否静默授权，true：静默【不需要授权】；false：需要授权
     * @param params      @{@link Nullable} 授权页面需携带的参数信息，可为空
     *
     * @return
     */
    public static String getWebAuthorize(String appid, String redirectUrl, boolean silent, String params) {
        try {
            //redirectUrl = URLEncoder.encode(redirectUrl, "UTF-8");
            return String.format(WECHAT_WEB_AUTHORIZE, appid, redirectUrl, silent ? WECHAT_WEB_AUTHORIZE_BASE : WECHAT_WEB_AUTHORIZE_USERINFO,
                    null == params ? "" : params);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("url转码失败，redirectUrl:{},silent:{};params:{}", redirectUrl, silent, params);
        }
        return null;
    }

    /**
     * 获取网页授权调用凭证
     * 【同时返回了用户openID，如果是静默授权，流程到此已经可以匹配用户信息】
     *
     * @param appid
     * @param secret
     * @param code
     *
     * @return
     */
    public static AuthAccessToken getWebAuthorizeAccesstoken(String appid, String secret, String code) {
        Map<String, Object> paramMap = new HashMap<>();
        AuthAccessToken tokenResult = new AuthAccessToken();
        paramMap.put("appid", appid);
        paramMap.put("secret", secret);
        paramMap.put("code", code);
        paramMap.put("grant_type", GRANT_TYPE_AUTHORIZATION_CODE);
        ResponseEntity<AuthAccessToken> responseEntity = RestHttpUtil.get()
                                                                     .url(AUTHORIZE_CODE_ACCESSTOKEN)
                                                                     .paramMap(paramMap)
                                                                     .execute(new ParameterizedTypeReference<AuthAccessToken>() {
                                                                     });
        LOGGER.info("web授权code换取token结果,{}", responseEntity.getBody());
        tokenResult = Optional.ofNullable(responseEntity.getBody()).get();
        if (null != responseEntity.getBody()) {
            tokenResult = responseEntity.getBody();
        }
        return tokenResult;
    }

    /**
     * @param accessToken
     * @param openId
     *
     * @return
     */
    public static boolean authAccessTokenValidate(String accessToken, String openId) {
        CheckResult result = new CheckResult();
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("access_token", accessToken);
        paramMap.put("openid", openId);
        ResponseEntity<CheckResult> responseEntity =
                RestHttpUtil.get().url(AUTHORIZE_ACCESSTOKEN_AUTH).paramMap(paramMap).execute(new ParameterizedTypeReference<CheckResult>() {
                });
        if (responseEntity.getBody() != null) {
            result = responseEntity.getBody();

        }
        return result.checkOk();
    }

    /**
     * 远程微信请求生成二维码
     *
     * @param accessToken
     * @param paramMap
     *
     * @return
     */
    private static QrCodeResult getQrCode(String accessToken, String body) {
        QrCodeResult qrCodeResult = new QrCodeResult();
        ResponseEntity<QrCodeResult> responseEntity = RestHttpUtil.post()
                                                                  .url(WECHAT_PA_QRCODE_URL + accessToken)
                                                                  .body(body)
                                                                  .execute(new ParameterizedTypeReference<QrCodeResult>() {
                                                                  });
        if (responseEntity.getBody() != null) {
            qrCodeResult = (QrCodeResult) responseEntity.getBody();
        }
        LOGGER.info("responseEntity:"+responseEntity.toString());
        LOGGER.info("responseEntity"+responseEntity.getStatusCode());
        LOGGER.info("errcode:"+responseEntity.getBody().getErrorcode());
        LOGGER.info("errmsg:"+responseEntity.getBody().getErrmsg());
        return qrCodeResult;
    }

    /**
     * post请求微信，发送客服消息、模板消息
     *
     * @param url
     * @param msger
     *
     * @return
     */
    private static String postWeChat(String url, IPoster msger) {
        String body = "";
        try {
            body = JacksonMapper.toJson(msger);
        } catch (Exception e) {
            LOGGER.error("Json转换异常：{}", e);
            return "";
        }

        int count = 1;
        ResponseEntity<String> responseEntity;
        do {
            responseEntity = RestHttpUtil.post()
                                         .url(url)
                                         .body(body)
                                         .execute(new ParameterizedTypeReference<String>() {
                                         });
        } while (HttpStatus.REQUEST_TIMEOUT.equals(responseEntity.getStatusCode()) && count++ <= WECHAT_API_RETRY_MAX);
        //TODOS
        LOGGER.info("postWeChat" + JSON.toJSONString(responseEntity));
        return responseEntity.getBody();
    }

}
