package com.drstrong.health.im.manager;

import com.drstrong.health.common.model.CommonResponse;

public interface ImPushManager {

    /**
     * 查询离线推送设置
     * https://doc.easemob.com/document/server-side/push.html#%E6%9F%A5%E8%AF%A2%E7%A6%BB%E7%BA%BF%E6%8E%A8%E9%80%81%E8%AE%BE%E7%BD%AE
     *
     * @param emUserId
     * @return
     */
    CommonResponse<String> getNotificationDetail(String emUserId);

    /**
     * 设置推送免打扰  精确到分
     * https://easemob.github.io/easemob-im-server-sdk/com/easemob/im/server/api/push/PushApi.html
     * https://doc.easemob.com/document/server-side/push.html#%E8%AE%BE%E7%BD%AE%E7%A6%BB%E7%BA%BF%E6%8E%A8%E9%80%81
     *
     * @param username
     * @param pushSwitch
     * @param noDisturbingSwitch
     * @param ignoreInterval
     * @return
     */
    CommonResponse<Void> setNotification(String username, boolean pushSwitch, boolean noDisturbingSwitch, String ignoreInterval);

    /**
     * 设置推送免打扰  精确到分
     * https://easemob.github.io/easemob-im-server-sdk/com/easemob/im/server/api/push/PushApi.html
     * https://doc.easemob.com/document/server-side/push.html#%E8%AE%BE%E7%BD%AE%E7%A6%BB%E7%BA%BF%E6%8E%A8%E9%80%81
     *
     * @param noDisturbingSwitch
     * @param username
     * @param ignoreInterval
     * @return
     */
    // CommonResponse<Void> noDisturbingSetting(boolean noDisturbingSwitch, String username, String ignoreInterval);

    /**
     * 设置接收新消息通知
     * https://easemob.github.io/easemob-im-server-sdk/com/easemob/im/server/api/push/PushApi.html
     *
     * @param username
     * @param pushSwitch  0-关闭  1-打开
     * @return
     */
    // CommonResponse<Void> setPushSwitch(String username, Integer pushSwitch);


    /**
     * 取消推送免打扰。
     * https://easemob.github.io/easemob-im-server-sdk/com/easemob/im/server/api/push/PushApi.html
     *
     * @param emUserId
     * @return
     */
    // CommonResponse<Void> closeNotificationNoDisturbing(String emUserId);

    /**
     * 设置推送免打扰  小时维度
     * https://easemob.github.io/easemob-im-server-sdk/com/easemob/im/server/api/push/PushApi.html
     *
     * @param emUserId
     * @param startTime
     * @param endTime
     * @return
     */
    // CommonResponse<Void> openNotificationNoDisturbing(String emUserId, int startTime, int endTime);

}
