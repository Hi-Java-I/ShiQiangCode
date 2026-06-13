package com.naiterui.ehp.bs.doctor.reponse;

import com.naiterui.ehp.bs.doctor.vo.PAMessageVo;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/4/28 14:31
 */
@Data
public class NoticeMessageResponse implements Serializable {

    /**
     * 消息
     */
    private PAMessageVo paMessageVo;

    /**
     * 公告
     */
    private NoticeVO noticeVO;

}
