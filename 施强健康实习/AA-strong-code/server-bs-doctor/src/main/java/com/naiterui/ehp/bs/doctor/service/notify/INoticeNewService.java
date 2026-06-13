package com.naiterui.ehp.bs.doctor.service.notify;

import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeTypeVO;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;

import java.util.List;

/**
 * @author zws
 * 医生消息通知
 */
public interface INoticeNewService {

    /**
     * 系统消息类型列表
     */
    List<NoticeTypeVO> getTypeList(Long ucDoctorId) throws Exception;

    /**
     * 运营活动通知列表
     */
    PageResult<NoticeVO> getDetailList(Long ucDoctorId, Integer noticeType, PageRequestDTO pageRequestDTO);


    /**
     * 发送医生系统通知
     */
    void sendDoctorNotice(NoticePushMqRequest noticePushMqRequest);

    Long sendDoctorNoticeToMiddleGround(NoticePushMqRequest noticePushMqRequest);
}
