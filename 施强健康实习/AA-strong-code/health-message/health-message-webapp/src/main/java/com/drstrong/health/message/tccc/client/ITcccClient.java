package com.drstrong.health.message.tccc.client;

import com.drstrong.health.message.tccc.dto.CreateSeatDTO;
import com.tencentcloudapi.ccc.v20200210.models.*;
import org.springframework.stereotype.Component;

/**
 * @author lx
 * @date 2023/2/14 10:06
 */
@Component
public interface ITcccClient {

    /**
     * 获取坐席登录token，客户端唤起小程序拨打电话时，需要坐席点的登录token
     * 由于每次登录时token都不一样，腾讯建议不要缓存此token，什么时候要什么时候取
     * 参考：https://cloud.tencent.com/document/product/679/49227
     *
     * @param seatEmail 座位电子邮件
     * @return {@link String}
     */
    String getSeatLoginToken(String seatEmail);

    /**
     * 注册tccc坐席
     * 参考：https://cloud.tencent.com/document/product/679/49677
     *
     * @param createSeatDTO
     * @param useMobileAccept     是否开启手机接听
     * @return boolean
     */
    boolean registerOneSeat(CreateSeatDTO createSeatDTO, boolean useMobileAccept);

    /**
     * 修改坐席信息
     * 参考：https://cloud.tencent.com/document/product/679/76322
     *
     * @param modifyStaffRequest
     * @return boolean
     */
    boolean modifySeat(ModifyStaffRequest modifyStaffRequest);

    /**
     * 申请运营商白名单号码
     * 客服注册后，必须将自己的手机号添加到运行商白名单中，否者不能使用手机接听功能
     * 参考：https://cloud.tencent.com/document/product/679/83127
     *
     * @param calleePhones 被叫手机号（指的是客服手机号，此时是固话呼叫客服），不带0086前缀
     * @return boolean
     */
    boolean applyWhiteListPhoneNumber(String[] calleePhones);

    /**
     * 客服绑定技能组
     * 参考：https://cloud.tencent.com/document/product/679/58190
     *
     * @param seatEmail     坐席电子邮件
     * @param skillGroupIds 技能组id
     * @return boolean
     */
    boolean seatBindSkillGroup(String seatEmail, Long[] skillGroupIds);

    String createSDKLoginToken();

    void hangUpCall(String sessionId);

    String createSDKLoginTokenV2();

}
