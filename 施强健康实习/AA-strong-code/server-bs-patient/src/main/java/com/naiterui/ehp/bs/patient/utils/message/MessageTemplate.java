package com.naiterui.ehp.bs.patient.utils.message;

/**
 * <pre>
 * 统一处理消息接口类
 * </pre>
 *

 * @date 2018/10/31 9:43
 * @since 1.0.0
 */
public interface MessageTemplate {

    Integer send(String json,Integer templateId);


    Integer sendTemplateMessage(String json,Integer templateId);
}
