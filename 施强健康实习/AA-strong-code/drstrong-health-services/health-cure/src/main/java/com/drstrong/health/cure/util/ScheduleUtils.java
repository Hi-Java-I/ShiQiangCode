package com.drstrong.health.cure.util;

import com.drstrong.health.cure.feign.ScheduleFeign;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 调度任务Utils
 *
 * @author Gaoll
 * @since HZD-1.0.0
 */
@Component
public class ScheduleUtils {

    @Autowired
    private ScheduleFeign scheduleFeign;

    /**
     * 字段或域定义：<code>TASK_TYPE_GENERAL</code>
     */
    public static final int TASK_TYPE_GENERAL = 1;
    /**
     * 首单五折优惠-结束通知：<code>TASK_TYPE_DISCOUNT_END</code>
     */
    public static final int TASK_TYPE_DISCOUNT_END = 2;
    /**
     * 首单五折优惠-开始通知：<code>TASK_TYPE_DISCOUNT_START</code>
     */
    public static final int TASK_TYPE_DISCOUNT_START = 3;
    /**
     * 患者视频预约-未按时支付（患者）：<code>TASK_TYPE_RESERVATION</code>
     */
    public static final int TASK_TYPE_RESERVATION_NOTPAID = 4;
    /**
     * 患者视频预约-未按时发起视频（医生）：<code>TASK_TYPE_RESERVATION_NOTSTART</code>
     */
    public static final int TASK_TYPE_RESERVATION_NOTSTART = 5;
    /**
     * 患者视频预约-到点提醒（医生）：<code>TASK_TYPE_RESERVATION_NOTSTART</code>
     */
    public static final int TASK_TYPE_RESERVATION_START = 6;
    /**
     * 医生APP-公告-开始：<code>TASK_TYPE_NOTICE_START</code>
     */
    public static final int TASK_TYPE_NOTICE_START = 7;
    /**
     * 医生APP-公告-结束：<code>TASK_TYPE_NOTICE_END</code>
     */
    public static final int TASK_TYPE_NOTICE_END = 8;

    /**
     * 业务区域-修改业务区域-开始：<code>TASK_TYPE_AREA_TASK_UPDATE</code>
     */
    public static final int TASK_TYPE_AREA_TASK_UPDATE = 9;

    /**
     * 退款任务<code>TASK_TYPE_REFUND_ORDER</code>
     */
    public static final int TASK_TYPE_REFUND_ORDER = 10;

    /**
     * 生成会话明细文件后 传输会话明细到银川服务器的任务
     */
    public static final int TASK_TYPE_TRANSPORTSESSIONDETAIL_START = 11;
    /**
     * 用户流失调查，发送邮件任务
     */
    public static final int TASK_TYPE_QUESTIONNAIRE_USER = 12;

    /**
     * 医生自定义二维码策略消息任务
     */
    public static final int TASK_TYPE_CUSTOM_QRCODE_MSG = 13;

    /**
     * B2C-订单自动发货
     */
    public static final int B2C_ORDER_AUTO_PROCESS = 14;
    /**
     * accessToken刷新任务
     */
    public static final int TASK_TYPE_ACCESS_TOKEN = 15;
    /**
     * 患者用药提醒任务
     */
    public static final int TASK_TYPE_DRUG_REMIND = 16;
    /**
     * 患者处方未购提醒任务
     */
    public static final int TASK_TYPE_DRUG_UNBUY = 17;
    /**
     * 问卷发送任务
     */
    public static final int TASK_TYPE_SURVEY_SEND = 18;

    /**
     * 定时移除过期用药提醒
     */
    public static final int TASK_TYPE_DRUG_REMIND_VALID = 19;

    /**
     * 定时移除过期用药提醒
     */
    public static final int TASK_TYPE_SERVICE_PACK_EXPIRED = 20;
    /**
     * 定时移除过期用药提醒
     */
    public static final int TASK_TYPE_RESET_COUPON_OF_SERVICE_PACK = 21;
    /**
     * 添加通用任务
     * ScheduleUtils.addCommonTask()
     *
     * @param invokeTime 触发时间
     * @param timeStamp  通用任务时间戳
     * @param callBack   业务回调URL
     * @param paramMap   业务回调参数
     * @return
     * @throws JsonProcessingException
     * @Author Gaoll
     * @Date 2016年7月28日
     * @since HZD-1.0.0
     */
    public boolean addCommonTask(String invokeTime, Long timeStamp,
                                        String callBack, Map<String, String> paramMap) {
        Map<String, String> params = new HashMap<>();
        params.put("timeStamp", timeStamp + "");
        params.put("invokeTime", invokeTime);
        params.put("callBack", callBack);
        if (null != paramMap && !paramMap.isEmpty()) {
            params.put("paramJson", JacksonUtils.toJsonString(paramMap));
        }
        HttpVO resultVO = scheduleFeign.commonTaskAdd(params);
        return null != resultVO && 200 == resultVO.getStatus();
    }

    /**
     * 移除通用任务
     * ScheduleUtils.reomveCommonTask()
     *
     * @param timeStamp 通用任务时间戳
     * @return
     * @Author Gaoll
     * @Date 2016年7月28日
     * @since HZD-1.0.0
     */
    public boolean removeCommonTask(Long timeStamp) {

        Map<String, String> params = new HashMap<>();
        params.put("timeStamp", timeStamp + "");

        HttpVO resultVO = scheduleFeign.commonTaskCancel(params);
        return null != resultVO && 200 == resultVO.getStatus();
    }

    /**
     * 添加自定义任务
     * ScheduleUtils.addCustomerTask()
     * taskType + unionId 保证任务的唯一性 用于后续取消任务
     * @param taskType   自定义任务类型(TASK_TYPE_*)
     * @param invokeTime 触发时间
     * @param unionId    自定义任务业务id
     * @param callBack   业务回调URL
     * @param paramMap   业务回调参数
     * @return
     * @throws JsonProcessingException
     * @Author Gaoll
     * @Date 2016年7月28日
     * @since HZD-1.0.0
     */
    public boolean addCustomerTask(String invokeTime, Integer taskType,
                                          String unionId, String callBack, Map<String, String> paramMap) {

        Map<String, String> params = new HashMap<>();
        params.put("invokeTime", invokeTime);
        params.put("taskType", taskType.toString());
        params.put("unionId", unionId);
        params.put("callBack", callBack);
        if (null != paramMap && !paramMap.isEmpty()) {
            params.put("paramJson", JacksonUtils.toJsonString(paramMap));
        }
        HttpVO resultVO = scheduleFeign.customerTaskAdd(params);
        return null != resultVO && 200 == resultVO.getStatus();
    }

    /**
     * 移除自定义任务
     * ScheduleUtils.removeCustomerTask()
     *
     * @param taskType 自定义任务类型(TASK_TYPE_*)
     * @param unionId  自定义任务业务id
     * @return
     * @Author Gaoll
     * @Date 2016年7月28日
     * @since HZD-1.0.0
     */
    public boolean removeCustomerTask( Integer taskType, String unionId) {

        Map<String, String> params = new HashMap<>();
        params.put("taskType", taskType.toString());
        params.put("unionId", unionId);
        HttpVO resultVO = scheduleFeign.customerTaskCancel(params);
        return null != resultVO && 200 == resultVO.getStatus();
    }

    public static class HttpVO {

        private int status;
        private String data;

        public HttpVO() {
            super();
        }

        public HttpVO(int status, String data) {
            super();
            this.status = status;
            this.data = data;
        }

        public int getStatus() {
            return this.status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getData() {
            return this.data;
        }

        public void setData(String data) {
            this.data = data;
        }

        @Override
        public String toString() {
            return "HttpVO{" + "status=" + this.status + ", data='" + this.data + '\'' + '}';
        }
    }
}
