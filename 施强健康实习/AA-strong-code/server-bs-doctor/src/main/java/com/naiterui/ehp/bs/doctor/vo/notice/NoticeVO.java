package com.naiterui.ehp.bs.doctor.vo.notice;

import com.drstrong.health.log.vo.NoticePushVO;
import com.naiterui.ehp.bs.doctor.domain.NoticeDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 公告推送
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "NoticeVO", description = "公告")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeVO {

    @ApiModelProperty(value = "推送id")
    private String id;

    @ApiModelProperty(value = "详情id")
    private Long noticeDetailId;

    @ApiModelProperty(value = "通知标题")
    private String noticeInfoTitle;

    @ApiModelProperty(value = "封面图片")
    private String noticeInfoCoverImg;

    @ApiModelProperty(value = "封面图片")
    private String imgUrl;

    @ApiModelProperty(value = "公告内容")
    private String noticeInfoContent;

    @ApiModelProperty(value = "通知时间")
    private Long noticeInfoSendTime;

    @ApiModelProperty(value = "通知来源")
    private String noticeInfoSource;

    @ApiModelProperty(value = "通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助")
    private Integer noticeInfoClientType;

    @ApiModelProperty(value = "通知类型id")
    private Integer noticeTypeId;

    @ApiModelProperty(value = "业务id")
    private String businessId;

    @ApiModelProperty(value = "通知类型状态，0-无效，1-有效")
    private Integer noticeTypeStatus;

    @ApiModelProperty(value = "是否已读：0未读 1已读")
    private Integer isRead;

    public static List<NoticeVO> buildList(List<NoticePushVO> noticePushVoList, List<NoticeDetail> noticeDetailList) {
        Map<Long, NoticeDetail> noticeDetailMap = noticeDetailList.stream().collect(Collectors.toMap(com.naiterui.ehp.bs.doctor.domain.NoticeDetail::getId, x -> x, (x, y) -> x));
        List<NoticeVO> noticeVoList = new ArrayList<>();
        for (NoticePushVO noticePushVO : noticePushVoList) {
            NoticeDetail noticeDetail = noticeDetailMap.get(Long.parseLong(noticePushVO.getBusinessId()));
            noticeVoList.add(buildVo(noticePushVO, noticeDetail));
        }
        return noticeVoList;
    }

    public static NoticeVO buildVo(NoticePushVO noticePushVO, NoticeDetail noticeDetail) {
        if (Objects.isNull(noticePushVO) || Objects.isNull(noticeDetail)) {
            return null;
        }
        return new NoticeVO().setId(noticePushVO.getId())
                .setNoticeDetailId(noticeDetail.getId())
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
    }
}
