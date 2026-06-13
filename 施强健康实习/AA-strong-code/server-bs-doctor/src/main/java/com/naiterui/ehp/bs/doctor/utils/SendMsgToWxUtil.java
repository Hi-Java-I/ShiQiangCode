/**
* 
*/
package com.naiterui.ehp.bs.doctor.utils;

import java.io.IOException;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.constants.CommonConstant;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bs.doctor.prodocl.CommonNotice;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;

/**
 * 发送微信工具类
 * @author fanjd
 * @since 1.0.0
 */
public class SendMsgToWxUtil {
    /**
     * 日志对象：<code>LOGGER</code>
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(SendMsgToWxUtil.class);

    public static boolean sendToWX(String url, Long userId, CommonNotice noticeInfo) {

        if (null == noticeInfo || null == noticeInfo.toJson(noticeInfo)) {
            LOGGER.error("sendWxNotice ERROR ; illegal param : infoClass={},infoValue={}",
                         null == noticeInfo ? "NULL" : noticeInfo.getClass().getName(), null == noticeInfo ? "NULL" : noticeInfo.toString());
            return false;
        }
        HttpVO resultVO = HttpClientUtil.doPost(url, noticeInfo.toJson(noticeInfo));
        if (null != resultVO && resultVO.getStatus() == HttpStatus.SC_OK) {
            JsonNode dataNode = null;
            try {
                dataNode = JacksonMapper.toNode(resultVO.getData());
            } catch (IOException e) {
                LOGGER.error("sendWxNotice return data to json ERROR,data:{},exception:{}", resultVO.getData(), e.getMessage(), e);
                return false;
            }
            if (dataNode.get("code") != null && dataNode.get("code").asInt() == CommonConstant.SUCCESS_CODE) {
                LOGGER.info("sendWxNotice SUCCESS : userId={},noticeInfo={}", userId, noticeInfo.toString());
                return true;
            } else {
                LOGGER.info("sendWxNotice  ERROR : userId={},errMsg={},noticeInfo={}", userId, dataNode.get("msg").asText(),
                            noticeInfo.toString());
            }
        } else {
            LOGGER.info("sendWxNotice  ERROR : userId={},resultVO={},noticeInfo={}", userId, resultVO, noticeInfo.toString());
        }
        return false;
    }
}
