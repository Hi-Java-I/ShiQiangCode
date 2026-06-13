package com.naiterui.ehp.bs.cms.modules.doctorNotice.service;

import com.naiterui.ehp.bp.domain.BannerInfo;

import java.util.List;

public interface IDoctorNoticeService {
    /**
     * 医生身份证到期通知
     */
    void noticeDoctorIdentityCardExpire(List<Integer> param);

    /**
     * 医生运营通知
     */
    void noticeDoctorOperateActivity(BannerInfo bannerInfo);
}
