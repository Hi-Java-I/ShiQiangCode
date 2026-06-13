package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.request.SendAppNoticeReq;
import com.naiterui.ehp.bs.doctor.vo.NoticeBoardInfoVO;

/**
 * @author huangpeng
 * @description AppNoticeBoardService
 * @since 2025/3/13
 */

public interface AppNoticeBoardService {

    void saveProjectNotice(SendAppNoticeReq sendAppNoticeReq);

    void updateNoticeRead(Long noticeId);

    NoticeBoardInfoVO getNoticeBoardInfo(Integer noticeType, Long ucUserId, Integer roleId);

}
