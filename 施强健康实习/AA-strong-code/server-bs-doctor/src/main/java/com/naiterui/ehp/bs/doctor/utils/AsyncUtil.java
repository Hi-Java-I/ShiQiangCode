package com.naiterui.ehp.bs.doctor.utils;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.springframework.core.task.TaskExecutor;

import com.naiterui.ehp.bp.domain.ConsultSession;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.context.SpringContextHolder;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;

/**
 * 异步线程池工具类

 * @since 2.0.0
 */
public class AsyncUtil {

    /**
     * 线程池：<code>taskExecutor</code>
     */
    private static TaskExecutor taskExecutor = SpringContextHolder.getBean(TaskExecutor.class);
    /**
     * <日志>
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(AsyncUtil.class);

    /**
     * 关闭会话，生成账单，异步通知患者端
     * AsyncUtil.patientBillPush()

     * @Date 2016年1月15日
     * @since 2.0.0
     * @param session 会话
     * @param doctorId 医生id
     * @param doctorName 医生姓名
     * @param patientId 患者id
     * @param patientOpenId 患者OpenId
     * @param payType 会话费用类型
     */
    public static void patientBillPush(final ConsultSession session, final Long doctorId, final String doctorName, final Long patientId,
            final String patientOpenId, final Integer payType, final Boolean isManual, final Boolean isDeletePatient) {
        /*
         * 如果删除患者操作则不再给患者发消息
         */
        if (isDeletePatient) {
            return;
        }
        taskExecutor.execute(() -> {
            try {

                // 会话结束，生成账单，触发患者端提示
                String pathUrl = ConfigUtil.getString("weixin.patient.bill");
                Map<String, Object> params = new HashMap<>();
                String duration = DateUtil.getDurationStr(session.getStartTime().getTime(), session.getEndTime().getTime());
                params.put("type", "bill");
                params.put("consultId", session.getId());
                params.put("openId", patientOpenId);
                params.put("doctorName", doctorName);
                params.put("doctorId", doctorId);
                params.put("patientId", patientId);
                params.put("payType", payType + 1);
                params.put("chatTime", duration);
                params.put("isDeletePatient", isDeletePatient);// 患者是否已被删除
                String msgtype = isManual ? "3" : "2";
                params.put("msgtype", msgtype);// 手动关闭会话,
                LOGGER.info(JacksonMapper.toJson(params));
                HttpVO resultVO = HttpClientUtil.doPost(pathUrl, JacksonMapper.toJson(params));
                if (null != resultVO && resultVO.getStatus() == 200) {
                    LOGGER.info(" patientBillPush SUCCESS ; IM关闭会话，生成账单，异步通知患者端成功。 params {},resultData {}", params.toString(),
                            resultVO.getData());
                }

            } catch (Exception e) {

                LOGGER.error(" patientBillPush ERROR ; IM关闭会话，生成账单，异步通知患者端异常 : sessionId {},doctorId {},patientId {}", session.getId(),
                        doctorId, patientId);
            }

        });
    }

}
