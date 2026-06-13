package com.naiterui.ehp.bs.wechat.service;

import com.naiterui.ehp.bs.wechat.param.custom.BaseCustomParam;

/**
 * 客服消息api
 * @author zhoupeipei
 * @date 2019-06-18 10:06
 * @since 1.0.0
 */
public interface ICustomMsgApiService {
    /**
     * 以客服消息的形式发送系统消息【文本类型】
     * @param openId
     * @param content  <p>格式化好的消息内容,对于超链接或小程序跳转处理示例如下：</p>
     *                 <p>超链接：文本内容<a href="http://www.qq.com">点击跳连接</a></p>
     *                 <p>小程序：文本内容<a href="http://www.qq.com" data-miniprogram-appid="appid" data-miniprogram-path="pages/index/index">点击跳小程序</a></p>
     */
    void sendSystemMsg(Integer agencyId, String openId,String content);


    /**
     * 根据用户回复数字发送指定消息
     * @param agencyId
     * @param openId
     * @param navigationWords
     * 1-医生列表
     * 2-医生助手
     * 3-医生详情
     * 4-我的订单
     * 5-联系客服
     */
    void sendSystemMsgByNavigationWords(Long ucPatientId, Integer agencyId, String openId, String navigationWords);


    /**
     * 发送客服消息
     *
     * @param customMsgParam
     */
    void sendCustomMsg(Integer agencyId, BaseCustomParam customMsgParam);

}
