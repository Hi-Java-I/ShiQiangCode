/**
* 
*/
package com.naiterui.ehp.bs.doctor.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.doctor.dao.mongo.PushBatchDao;
import com.naiterui.ehp.bs.doctor.vo.PushBatch;

/**
 * push发送公共类
 * @author fangguanhong
 * @since 1.0.0
 */
public class PushUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(PushUtil.class);

    /** push发送调用服务地址 */
    public static final String PUSH_MESSAGE_SERVER = ConfigUtil.getString("push.message.server");
    /** 批量push发送通知地址 */
    public static final String BATCH_PUSH_MESSAGE_SERVER = ConfigUtil.getString("batchpush.message.server");

    /**
     * 批量发送push
     * PushUtil.batchPush()
     * @Author fangguanhong
     * @Date 2016-5-14
     * @since 1.0.0
     * @param message 消息内容
     * @param linkUrl 链接地址
     * @param batchId 批次id
     * @param doctorIds 医生id列表
     */
    public static void batchPush(String message, String linkUrl, String batchId, List<Long> doctorIds, PushBatchDao pushBathDao) {
        // LOGGER.info("[push]批量发送push处理，入库mongo，参数为：" + message + ";" + linkUrl + ";" + batchId +
        // ";" + doctorIds + ";" + pushBathDao);
        // push任务批量入库mongo
        if (null != doctorIds && doctorIds.size() > 0) {
            List<PushBatch> pushBatchList = new ArrayList<>();
            for (Long doctorId : doctorIds) {
                PushBatch pushBatch = new PushBatch();
                pushBatch.setUserType("d");
                pushBatch.setUserId(doctorId);
                pushBatch.setMessage(message);
                pushBatch.setLinkUrl(linkUrl);
                pushBatch.setBatchId(batchId);
                pushBatchList.add(pushBatch);
            }
            pushBathDao.saveMessage(pushBatchList);
            // 调用messageServer接口去通知进行批量push任务执行
            Map<String, String> params = new HashMap<>();
            params.put("userType", "d");
            params.put("pushBatchId", batchId);
            LOGGER.error("[push]调用MessageServer批量发送push通知接口参数地址：" + PushUtil.BATCH_PUSH_MESSAGE_SERVER + ";参数为：" + params);
            HttpVO resultVo = HttpClientUtil.doMapParamPost(PushUtil.BATCH_PUSH_MESSAGE_SERVER, params);
            LOGGER.error("[push]调用MessageServer批量发送push通知接口返回结果为：" + resultVo.getStatus() + ";" + resultVo.getData());
        }
    }

    /**
     * 批量发送push
     * PushUtil.batchPush()
     * @Author Gaoll
     * @Date 2016年7月15日
     * @since 2.5.0
     * @param message
     * @param linkUrl
     * @param batchId
     */
    public static void batchPush(String message, String linkUrl, String batchId) {
        Map<String, String> params = new HashMap<>();
        params.put("userType", "d");
        params.put("pushBatchId", batchId);
        LOGGER.error("[push]调用MessageServer批量发送push通知接口参数地址：" + PushUtil.BATCH_PUSH_MESSAGE_SERVER + ";参数为：" + params);
        HttpVO resultVo = HttpClientUtil.doMapParamPost(PushUtil.BATCH_PUSH_MESSAGE_SERVER, params);
        LOGGER.error("[push]调用MessageServer批量发送push通知接口返回结果为：" + resultVo.getStatus() + ";" + resultVo.getData());
    }

    /**
     * 指定用户发送push
     * PushUtil.pushMessage()
     * @Author fangguanhong
     * @Date 2016-5-14
     * @since 1.0.0
     * @param userId
     * @param pushMessage
     * @param linkUrl
     * @param userType 用户类型 {@link UserType}
     */
    public static void pushMessage(Long userId, String pushMessage, String linkUrl, UserType userType) {
        LOGGER.info("[push]指定用户发送push处理，直接请求messageServer，参数为：" + userId + ";" + pushMessage + ";" + linkUrl + ";" + userType);
        Map<String, String> params = new HashMap<>();
        if (userType == UserType.DOCTOR) {
            params.put("userType", "d");
        } else {
            params.put("userType", "p");
        }
        params.put("userId", userId + "");
        params.put("pushMessage", pushMessage);
        params.put("linkUrl", linkUrl);
        LOGGER.error("[push]调用MessageServer指定用户发送push接口参数地址：" + PushUtil.PUSH_MESSAGE_SERVER + ";参数为：" + params);
        HttpVO resultVo = HttpClientUtil.doMapParamPost(PushUtil.PUSH_MESSAGE_SERVER, params);
        LOGGER.error("[push]调用MessageServer指定用户发送接口返回结果为：" + resultVo.getStatus() + ";" + resultVo.getData());
    }

    /**
     * 患者端根据预约视频订单转态,发送push并将需要消息保存,供我的消息中展示。
     * PushUtil.pushMessage()
     * @Author chenlin
     * @Date 2016年7月29日
     * @since 1.0.0
     * @param patientId
     * @param message
     */
    public static void pushMessage(Long patientId, String message) {
        LOGGER.info("[push]指定患者用户发送push处理，直接请求messageServer，参数为：" + patientId + ";" + message + ";");
        Map<String, String> params = new HashMap<>();
        params.put("userType", "p");
        params.put("userId", String.valueOf(patientId));
        params.put("pushMessage", message);
        params.put("linkUrl", "naiteruiHome");
        LOGGER.error("[push]调用MessageServer指定用户发送push接口参数地址：" + PushUtil.PUSH_MESSAGE_SERVER + ";参数为：" + params);
        HttpVO resultVo = HttpClientUtil.doMapParamPost(PushUtil.PUSH_MESSAGE_SERVER, params);
        LOGGER.error("[push]调用MessageServer指定用户发送接口返回结果为：" + resultVo.getStatus() + ";" + resultVo.getData());
    }
}
