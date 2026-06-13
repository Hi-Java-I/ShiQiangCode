package com.drstrong.health.message.tccc.constant;

/**
 * @author lx
 * @date 2023/2/2 10:40
 */
public class Constants {

    /**
     * 腾讯云一次限制创建客服数量
     */
    public static final Integer TENCENT_CLOUD_LIMIT_CREATE_SEAT = 10;

    /**
     * 我国电话区号，注册tccc时手机号需要添加此前缀
     */
    public static final String PHONE_PREFIX = "0086";

    /**
     * 客户端唤起小程序路径格式
     *
     * sdkAppId 腾讯云呼叫中心应用 SDKAppID
     * userId 座席账号，一般为邮箱格式，即bd注册到tccc的邮箱
     * calleePhone 需要呼叫的电话号码，也就是患者手机号
     * calleeRemark 该电话的备注文案，可替代号码显示
     * uui 自定义参数，传入后将通过[CDR事件推送]返回，这里传入cdrId
     * token 坐席token：
     *         1 如果不传token，需要保证坐席注册时的手机号要和坐席微信绑定手机一致，否者不能唤起小程序拨打电话
     *         2 如果传token，无需保证手机号一致即可唤起小程序拨打电话（我们采用此方案）
     *
     * 参考文档：https://cloud.tencent.com/document/product/679/72013
     */
    public static final String CLIENT_OPEN_MINI_PROGRAM_PATH_FORMAT = "/pages/call/call?sdkAppId=%s&token=%s&userId=%s&calleePhone=%s&calleeRemark=%s&uui=%s&skillGroupId=%s";


    /**
     * 防客服注册时重复提交
     */
    public static final String REGISTER_TCCC_REDIS_KEY = "TCCC:REGISTER:SEAT:%s";

    /**
     * 通话记录重复提交
     */
    public static final String TCCC_RECORD_DEAL_KEY = "TCCC:RECORD:DEAL:%s";

}
