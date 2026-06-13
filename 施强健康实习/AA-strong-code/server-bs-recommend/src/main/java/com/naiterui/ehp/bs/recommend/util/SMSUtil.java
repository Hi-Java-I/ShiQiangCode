/**
 *
 */
package com.naiterui.ehp.bs.recommend.util;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.notice.SendMessageUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;

public class SMSUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(SMSUtil.class);

    private static SendMessageUtil sendMessageUtil;

    /**
     * 初始化短信接口
     */
    static {
        String url = ConfigUtil.getString("api.sms.singlesned.url");
        String appid = ConfigUtil.getString("api.sms.appid");
        sendMessageUtil = new SendMessageUtil(url, appid);
    }

    public enum Template {
        /**
         * 购药咨询提醒文案
         */
        REQUIER_REMIND_FIRST_TEMPLATE(ConfigUtil.getString("doctor.require.remind.msg.first.templateid")),
        /**
         * 购药咨询第二次提醒文案
         */
        REQUIER_REMIND_SECOND_TEMPLATE(ConfigUtil.getString("doctor.require.remind.msg.second.templateid")),

        /**
         * 医生向患者推送处方后提醒患者
         */
        RECOMMEND_REMIND_TO_PATIENT_TEMPLATE(ConfigUtil.getString("patient.recommend.remind.msg")),
        RECOMMEND_UNBUY_NOTICE_TEMPLATE(ConfigUtil.getString("patient.recom.notice.unbuy.templateid"));

        private String templateId;

        Template(String templateId) {
            this.templateId = templateId;
        }

        public String getTemplateId() {
            return this.templateId;
        }

        public void setTemplateId(String templateId) {
            this.templateId = templateId;
        }

    }

    /**
     * <根据模板发送短信>
     * @param phone
     * @param tmpl
     * @param args void <返回值描述>
     * @Throws 异常信息
     * @History 2015-8-21 下午2:30:02 by guoyongxiang
     */
    public static void sendSMS(String phone, Template tmpl, Object... args) {
        String templateId = tmpl.getTemplateId();
        try {
            if (StringUtils.isNotEmpty(templateId)) {
                sendMessageUtil.sendSms(phone, templateId, args);
                LOGGER.info("[smsSend]短信发送phone: {}, templateId: {}, params: {}", phone, templateId, args);
            } else {
                LOGGER.warn("[smsSend]短信模板内容为空phone: {}, templateId: {}, params: {}", phone, templateId, args);
            }
        } catch (Exception e) {
            LOGGER.warn("[smsSend]短信模板内容为空phone: {}, templateId: {}, params: {}", phone, templateId, args);
        }
    }

    /**
     * 异步短信发送方法
     * SMSUtil.asyncSendSMS()
     * @Date 2017年10月31日
     * @since 2.9.2
     * @param phone
     * @param tmpl
     * @param args
     */
    public static void asyncSendSMS(final String phone, final Template tmpl, final Object... args) {
        ThreadPoolUtil.execute(() -> sendSMS(phone, tmpl, args));
    }
}
