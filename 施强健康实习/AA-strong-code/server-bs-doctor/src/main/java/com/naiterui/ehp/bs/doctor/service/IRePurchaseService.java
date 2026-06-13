package com.naiterui.ehp.bs.doctor.service;


public interface IRePurchaseService {
    /**
     * 推荐1小时、24小时未购买发送微信通知
     * IRePurchaseService.getRecomRemind()
     * @Author fanjd
     * @Date 2017年6月14日
     * @since 1.0.0
     * @param status
     */
    void getRecomRemind(Integer status);

    /**
     * 更新发送周期
     * IRePurchaseService.updateSendCycle()
     * @Author fanjd
     * @Date 2017年6月12日
     * @since 1.0.0
     * @param patientId
     */
    void updateSendCycle(Long patientId);

    /**
     * 提交订单之后30天未有购买行为推送提醒
     * IRePurchaseService.rePurchaseRemind()
     * @Author fanjd
     * @Date 2017年6月15日
     * @since 1.0.0
     */
    void rePurchaseRemind();

    /**
     * 删除过期任务
     * IRePurchaseService.removeExpireTask()
     * @Author fanjd
     * @Date 2017年6月19日
     * @since 1.0.0
     * @param patientId
     */
    void removeExpireTask();
}
