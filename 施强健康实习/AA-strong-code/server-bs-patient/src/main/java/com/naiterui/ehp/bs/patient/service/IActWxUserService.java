package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.vo.activity.ActAwardHistoryVo;

public interface IActWxUserService {

    /**
     * 保存微信用户信息
     * @param openId
     * @param nickName
     * @param headImgUrl
     */
    ActAwardHistoryVo saveActWxUserInfo(String openId, String nickName, String headImgUrl);

    /**
     * 保存微信用户地址信息
     * @param openId
     * @param realName
     * @param phone
     * @param addressDetail
     */
    void saveAddressInfo(String openId, String addressDetail, String realName, String phone) throws BusinessException;

}
