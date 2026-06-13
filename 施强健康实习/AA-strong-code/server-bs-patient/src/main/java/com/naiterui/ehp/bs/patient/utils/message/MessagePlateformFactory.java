package com.naiterui.ehp.bs.patient.utils.message;

import com.naiterui.ehp.bp.utils.context.SpringContextHolder;

/**
 * 平台消息推送类工厂
 *
 * @Date:2018/10/31
 * @Time:19:56
 * @Version:V1.0
 */
public class MessagePlateformFactory {

    private static final int PHP_WX = 1;
    private static final int JAVA_WX = 2;

    public MessagePlateformFactory() {
    }

    public static MessageTemplate getMessage(int plateFormId) {
        MessageTemplate message = null;
        switch (plateFormId) {
            case PHP_WX:
                message = new PhpWXMessage();
                break;
            case JAVA_WX:
                message = SpringContextHolder.getBean(JavaWXMessage.class);
                break;
            default:
                break;
        }
        return message;

    }
}
