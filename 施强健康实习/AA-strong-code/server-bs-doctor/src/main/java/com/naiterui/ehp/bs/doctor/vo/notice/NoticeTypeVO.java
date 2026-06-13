package com.naiterui.ehp.bs.doctor.vo.notice;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.naiterui.ehp.bs.doctor.domain.NoticeType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 公告类型
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "NoticeTypeVO", description = "公告类型")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeTypeVO implements Serializable {

    @ApiModelProperty(value = "类型：1：行业新闻，2：医生学院，3：系统公告，4：系统通知，5：随访结果通知 6:运营通知 7：明日预约复诊")
    private Integer noticeType;

    @ApiModelProperty(value = "LOGO图")
    private String logo;

    @ApiModelProperty(value = "名称：医生学院等")
    private String name;

    @ApiModelProperty(value = "最近一条标题内容（如果为空说明患者没有这种类型消息）")
    private String title;

    @ApiModelProperty(value = "发送时间(时间戳)")
    private Long sendTime;

    @ApiModelProperty(value = "跳转页面")
    private String linkUrl;

    @ApiModelProperty(value = "未读数")
    private Integer unReadCount;

    @ApiModelProperty(value = "类型：1：公告 2：消息")
    private Integer type;

    public static List<NoticeTypeVO> buildListByNoticeTypeList(List<NoticeType> noticeTypeList) {
        List<NoticeTypeVO> noticeTypeVOList = new ArrayList<>();
        if (CollUtil.isEmpty(noticeTypeList)) {
            return noticeTypeVOList;
        }
        for (NoticeType noticeType : noticeTypeList) {
            if (NoticeTypeEnum.DR_RESERVE_STATISTICS.getCode().equals(noticeType.getNoticeTypeKind())) {
                continue;
            }
            NoticeTypeVO noticeListTypeVO = new NoticeTypeVO()
                    .setNoticeType(noticeType.getNoticeTypeKind())
                    .setLogo(noticeType.getNoticeTypeLogoImg())
                    .setName(noticeType.getNoticeTypeName());
            noticeTypeVOList.add(noticeListTypeVO);
        }
        return noticeTypeVOList;
    }
}
