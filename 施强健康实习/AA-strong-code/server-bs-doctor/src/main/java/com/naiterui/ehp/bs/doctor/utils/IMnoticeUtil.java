package com.naiterui.ehp.bs.doctor.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.domain.NoticeTopic;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;

/**
 * IM 系统公告、动态消息 推送工具类
 *
 * @since 2.0.0
 */
public class IMnoticeUtil {

    /**
     * 日志对象：<code>logger</code>
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(IMnoticeUtil.class);

    /**
     * 公告消息单人推送接口：<code>NOTICE_SINGLE_URL</code>
     */
    private static final String NOTICE_SINGLE_URL = ConfigUtil.getString("notice.single.url");
    /**
     * 公告消息批量推送接口：<code>NOTICE_BATCH_URL</code>
     */
    private static final String NOTICE_BATCH_URL = ConfigUtil.getString("notice.batch.url");
    /**
     * 账户动态单人推送接口：<code>DYNAMIC_SINGLE_URL</code>
     */
    private static final String DYNAMIC_SINGLE_URL = ConfigUtil.getString("dynamic.single.url");
    /**
     * PUSH群发接口：<code>BATCHPUSH_SERVER_URL</code>
     */
    private static final String BATCHPUSH_SERVER_URL = ConfigUtil.getString("batch.push.server");

    /**
     * 系统公告单人推送(单人推送不处理push逻辑)
     * IMnoticeUtil.singleTopicNotice()
     *
     * @param doctorId 医生id
     * @param topic    公告主题实体
     * @param message  待推送消息
     *
     * @return
     *
     * @throws Exception
     * @Date 2016年4月1日
     * @since 2.0.0
     */
    public static String singleTopicNotice(Long doctorId, NoticeTopic topic, String message) throws Exception {

        // 医生id校验
        if (null == doctorId) {
            LOGGER.error("系统公告-单人-推送 FAIL ; doctorId not exist : doctorId={}", doctorId);
            return "doctorId not exist";
        }
        // 公告主题不存在
        if (null == topic) {
            LOGGER.error("系统公告-单人-推送 FAIL ; topic not exist : doctorId={}", doctorId);
            return "notice topic not exist";
        }
        // 空消息校验
        if (StringUtils.isEmpty(message)) {
            LOGGER.error("系统公告-单人-推送FAIL ; noticeContentList is empty : doctorId={}", doctorId);
            return "noticeMessage is empty";
        }

        String targetUrl = IMnoticeUtil.getTargetUrl(topic);
        String noticeUrl = AppJumpProtocol.DR_WEB.parse(targetUrl);
        String noticeImg = topic.getLogoImg();

        Map<String, Object> messagesParam = new HashMap<>();
        messagesParam.put("headImg", ImageUrlUtil.genNoticePath(noticeImg));
        messagesParam.put("linkUrl", noticeUrl);
        messagesParam.put("content", message);
        messagesParam.put("time", System.currentTimeMillis());
        messagesParam.put("topic", topic.getId());
        messagesParam.put("title", topic.getName());

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("userId", doctorId.toString());
        paramMap.put("info", JacksonMapper.toJson(messagesParam));

        HttpVO resultVO = HttpClientUtil.doMapParamPost(NOTICE_SINGLE_URL, paramMap);
        if (resultVO == null || resultVO.getStatus() != 200) {
            LOGGER.error("系统公告-单人-推送 ERROR ; HTTP ERROR : doctorId={}", doctorId);
            throw new BusinessException(ExceptionCodes.HTTP_ERROR);
        } else {
            LOGGER.info("系统公告-单人-推送 SUCCESS ; doctorId={},topic={},resultDate {}", doctorId, topic.getId(), resultVO.getData());
        }
        return resultVO.getData();
    }

    /**
     * 个人动态推送(支持批量消息)
     * IMnoticeUtil.singleDynamics()
     *
     * @param doctor
     * @param dynamic
     *
     * @return
     *
     * @throws Exception
     * @Date 2016年1月16日
     * @since 2.0.0
     */
    public static String singleDynamics(Long doctorId, String dynamic) throws Exception {

        // 医生id校验
        if (null == doctorId) {
            LOGGER.error("个人动态-单人-推送 FAIL ; doctorId not exist : doctorId={}", doctorId);
            return "doctorId not exist";
        }
        // 空消息校验
        if (StringUtils.isEmpty(dynamic)) {
            LOGGER.error("个人动态-单人-推送 FAIL ; dynamics is empty : doctorId={}", doctorId);
            return "dynamicMessage is empty";
        }

        String dynamicUrl = AppJumpProtocol.DR_DYNAMIC.parse();
        String noticeImg = ConfigUtil.getString("img.notice.dynamic");

        Map<String, Object> messagesParam = new HashMap<>();
        messagesParam.put("headImg", ImageUrlUtil.genNoticePath(noticeImg));
        messagesParam.put("linkUrl", dynamicUrl);
        messagesParam.put("content", dynamic);
        messagesParam.put("time", System.currentTimeMillis());

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("userId", doctorId.toString());
        paramMap.put("info", JacksonMapper.toJson(messagesParam));

        HttpVO resultVO = HttpClientUtil.doMapParamPost(DYNAMIC_SINGLE_URL, paramMap);
        if (resultVO == null || resultVO.getStatus() != 200) {
            LOGGER.error("个人动态-单人-推送 ERROR ; HTTP ERROR ");
            throw new BusinessException(ExceptionCodes.HTTP_ERROR);
        } else {
            LOGGER.info("个人动态-单人-推送 SUCCESS ; resultDate {}", resultVO.getData());
        }
        return resultVO.getData();
    }

    public static String getTargetUrl(NoticeTopic topic) {
        try {
            String paramStr = URLEncoder.encode(",[{\"topic\":" + topic.getId() + "}]", "UTF-8");
            return UrlUtil.urlEncode(ConfigUtil.getString("url.notice.notice") + "?title=" + topic.getName() + "#postList") + paramStr;
        } catch (UnsupportedEncodingException e) {
            return ConfigUtil.getString("url.notice.notice") + "?title=" + topic.getName() + "#postList,[{\"topic\":" + topic.getId() + "}]";
        }
    }

}
