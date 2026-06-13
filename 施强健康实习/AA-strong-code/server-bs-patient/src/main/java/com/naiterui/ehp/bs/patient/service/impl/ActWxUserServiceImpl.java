package com.naiterui.ehp.bs.patient.service.impl;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.activity.ActAwardHistory;
import com.naiterui.ehp.bp.domain.activity.ActPrize;
import com.naiterui.ehp.bp.domain.activity.ActWxUser;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.dao.IActAwardHistroyDao;
import com.naiterui.ehp.bs.patient.dao.IActPrizeDao;
import com.naiterui.ehp.bs.patient.dao.IActWxUserDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IActWxUserService;
import com.naiterui.ehp.bs.patient.vo.activity.ActAwardHistoryVo;

@Service
public class ActWxUserServiceImpl implements IActWxUserService {

    @Autowired
    private IActWxUserDao actWxUserDao;

    @Autowired
    private IActAwardHistroyDao actAwardHistroyDao;

    @Autowired
    private IActPrizeDao actPrizeDao;

    /**
     * 保存微信用户信息
     * @param openId
     * @param nickName
     * @param headImgUrl
     */
    @Override
    public ActAwardHistoryVo saveActWxUserInfo(String openId, String nickName, String headImgUrl) {
        ActWxUser actWxUser = this.actWxUserDao.getActWxUserByOpenId(openId);
        String isHistory = com.naiterui.ehp.bs.patient.enums.Status.N.name();
        String isAddress = com.naiterui.ehp.bs.patient.enums.Status.N.name();
        String prizeCode = "";
        if (actWxUser == null) {
            actWxUser = new ActWxUser();
            actWxUser.setOpenId(openId);
            actWxUser.setNickName(nickName);
            actWxUser.setHeadImgUrl(headImgUrl);
            actWxUser.setCreateTime(new Date());
            actWxUser.setPhone("");
            actWxUser.setRealName("");
            this.actWxUserDao.save(actWxUser);
        } else {
            actWxUser.setNickName(nickName);
            actWxUser.setHeadImgUrl(headImgUrl);
            this.actWxUserDao.saveOrUpdate(actWxUser);
            // 判断是否抽过奖
            ActAwardHistory actAwardHistory = this.actAwardHistroyDao.getActAwardHistoryByOpenId(openId);
            if (actAwardHistory != null) {
                isHistory = com.naiterui.ehp.bs.patient.enums.Status.Y.name();
                // 判断是否存在收货地址
                if (StringUtils.isNotEmpty(actWxUser.getAddressDetail()) && StringUtils.isNotEmpty(actWxUser.getRealName())
                        && StringUtils.isNotEmpty(actWxUser.getPhone())) {
                    isAddress = com.naiterui.ehp.bs.patient.enums.Status.Y.name();
                }
                // 获取奖品信息
                ActPrize actPrize = this.actPrizeDao.get(actAwardHistory.getPrizeId());
                if (actPrize != null) {
                    prizeCode = actPrize.getCode();
                }
            }
        }
        // 返回参数
        ActAwardHistoryVo actAwardHistoryVo = new ActAwardHistoryVo();
        actAwardHistoryVo.setIsHistory(isHistory);
        actAwardHistoryVo.setIsAddress(isAddress);
        actAwardHistoryVo.setHeadImgUrl(headImgUrl);
        actAwardHistoryVo.setNickName(nickName);
        actAwardHistoryVo.setPrizeCode(prizeCode);
        return actAwardHistoryVo;
    }

    @Override
    public void saveAddressInfo(String openId, String addressDetail, String realName, String phone) throws BusinessException {
        ActWxUser actWxUser = this.actWxUserDao.getActWxUserByOpenId(openId);
        if (actWxUser != null) {
            actWxUser.setAddressDetail(addressDetail);
            actWxUser.setRealName(realName);
            actWxUser.setPhone(phone);
            this.actWxUserDao.saveOrUpdate(actWxUser);
        } else {
            throw new BusinessException(ExceptionCodes.ACTIVITY_USER_NO_EXITS);
        }

    }

}
