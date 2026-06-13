package com.drstrong.health.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.drstrong.health.log.vo.NoticePushVO;
import com.drstrong.health.message.model.response.notice.NoticeVO;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * notice_detail
 *
 * @author zws
 */
@Data
@Accessors(chain = true)
public class NoticeDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 通知标题
     */
    private String noticeDetailTitle;

    /**
     * 封面图片
     */
    private String noticeDetailCoverImg;

    /**
     * 公告内容
     */
    private String noticeDetailContent;

    /**
     * 通知时间
     */
    private Date noticeDetailSendTime;

    /**
     * 通知来源
     */
    private String noticeDetailSource;

    /**
     * 通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助
     */
    private Integer noticeDetailClientType;

    /**
     * 通知类型id
     */
    private Integer noticeTypeId;

    /**
     * 业务id
     */
    private String businessId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleteFlag;

    public static List<NoticeVO> transformNoticeVOList(List<NoticePushVO> noticePushVoList, List<NoticeDetail> noticeDetailList) {
        Map<Long, NoticeDetail> noticeDetailMap = noticeDetailList.stream().collect(Collectors.toMap(NoticeDetail::getId, x -> x, (x, y) -> x));
        List<NoticeVO> noticeVoList = new ArrayList<>();
        for (NoticePushVO noticePushVO : noticePushVoList) {
            NoticeDetail noticeDetail = noticeDetailMap.get(Long.parseLong(noticePushVO.getBusinessId()));
            NoticeVO noticeVO = new NoticeVO().setId(noticePushVO.getId())
                    .setNoticeInfoTitle(noticeDetail.getNoticeDetailTitle())
                    .setNoticeInfoCoverImg(noticeDetail.getNoticeDetailCoverImg())
                    .setNoticeInfoContent(noticeDetail.getNoticeDetailContent())
                    .setNoticeInfoSendTime(noticeDetail.getNoticeDetailSendTime().getTime())
                    .setNoticeInfoSource(noticeDetail.getNoticeDetailSource())
                    .setNoticeInfoClientType(noticeDetail.getNoticeDetailClientType())
                    .setNoticeTypeId(noticeDetail.getNoticeTypeId())
                    .setNoticeTypeStatus(noticePushVO.getDeleteFlag())
                    .setIsRead(noticePushVO.getIsRead())
                    .setBusinessId(noticeDetail.getBusinessId());
            noticeVoList.add(noticeVO);
        }
        return noticeVoList;
    }
}