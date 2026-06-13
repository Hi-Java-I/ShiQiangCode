package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.naiterui.ehp.bp.domain.NoticeInfo;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * APP端 系统公告VO
 *
 * @since 2.3.0
 */
@ApiModel(value = "NoticePageVO", description = "公告信息VO[2.13修改]")
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class NoticePageVO implements Serializable {

    private static final long serialVersionUID = -6021987164231564560L;

    @ApiModelProperty(value = "公告id")
    private Long id;

    @ApiModelProperty(value = "公告标题")
    private String title;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "公告状态")
    private Integer status;

    @ApiModelProperty(value = "公告主题id")
    private Long topicId;

    @ApiModelProperty(value = "公告主题名称")
    private String topic;

    @ApiModelProperty(value = "公告类型[1：图文,2：外链,3：纯文本]")
    private Integer noticeType;

    @ApiModelProperty(value = "封面图片")
    private String coverImg;

    @ApiModelProperty(value = "封面图片是否在正文显示[0:否,1:是]")
    private Integer showCoverImg;

    @ApiModelProperty(value = "公告正文")
    @JsonInclude(Include.NON_NULL)
    private String content;

    @ApiModelProperty(value = "公告正文(html转码后)")
    @JsonInclude(Include.NON_NULL)
    private String decodeContent;

    @ApiModelProperty(value = "APP按钮文案[2.13新增]")
    private String buttonComment;

    @ApiModelProperty(value = "宣教id[2.13新增]")
    private Long eduId;

    @ApiModelProperty(value = "宣教标题[2.13新增]")
    private String eduTitle;

    @ApiModelProperty(value = "宣教来源[2.13新增]")
    private String eduOrigin;

    @ApiModelProperty(value = "宣教链接URL[2.13新增]")
    private String eduUrl;

    @ApiModelProperty(value = "患者阅读数[2.13新增]")
    private int readCount;

    @ApiModelProperty(value = "超链接指向哪里[1：个人中心,2：宣教页][2.13新增]")
    private Integer urlType;

    @ApiModelProperty(value = "是否可分享：0/否；1/是[2.17新增]")
    private Integer share;

    /**
     * 根据实体构建VO
     *
     * @param noticeInfo
     */
    public NoticePageVO(NoticeInfo noticeInfo) {

        String coverImg = noticeInfo.getCoverImg();
        if (StringUtils.isNotEmpty(coverImg)) {
            this.coverImg = ImageUrlUtil.genNoticePath(noticeInfo.getCoverImg());
            this.showCoverImg = noticeInfo.getShowCoverImg();
        }
        this.endTime = noticeInfo.getEndTime();
        this.id = noticeInfo.getId();
        this.noticeType = noticeInfo.getNoticeType();
        this.startTime = noticeInfo.getStartTime();
        this.status = noticeInfo.getStatus();
        this.title = noticeInfo.getTitle();
        this.topicId = noticeInfo.getTopicId();
        this.share = (null != noticeInfo.getShare() && !noticeInfo.getShare()) ? NoticeInfo.SHART_N : NoticeInfo.SHARE_Y;
        // TODO
        // TODO
    }

    public NoticePageVO() {
        super();
    }

}
