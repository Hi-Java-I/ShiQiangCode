package com.naiterui.ehp.bs.doctor.service.notify;

import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.doctor.reponse.NoticeMessageResponse;
import com.naiterui.ehp.bs.doctor.request.NoticeMessageQueryRequest;
import com.naiterui.ehp.bs.doctor.vo.PAMessageVo;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeTypeVO;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/4/27 13:51
 */
public interface INoticeMessageService {
    /**
     * 首页公告消息轮播列表
     *
     * @return
     */
    List<NoticeTypeVO> homeList();

    /**
     * 公告消息页列表
     *
     * @return
     */
    NoticeMessageResponse list();

    /**
     * 公告页列表分页
     *
     * @return
     */
    PageResult<NoticeVO> noticePage(NoticeMessageQueryRequest request);

    /**
     * 公告已读
     */
    void noticeRead(Long id);

    /**
     * 消息页列表分页
     *
     * @return
     */
    PageResult<PAMessageVo> messagePage(NoticeMessageQueryRequest request);

    /**
     * 消息已读
     */
    void messageRead(List<Long> id);
}
