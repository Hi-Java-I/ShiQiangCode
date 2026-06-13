package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description NoticeBoardInfoVO
 * @since 2025/3/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeBoardInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("通知ID")
    private Long noticeId;

    @ApiModelProperty("通知类型:NoticeTypeEnum")
    private Integer noticeType;

    @ApiModelProperty("通知标题")
    private String title;

    @ApiModelProperty("通知消息内容")
    private String noticeContent;

    @ApiModelProperty("业务ID")
    private Long bussinessId;

    @ApiModelProperty("业务编码")
    private String bussinessCode;

    @ApiModelProperty("项目类型，0默认类型 1数字营销")
    private Integer projectType;

    @ApiModelProperty("项目跳转URL（目前只有数字营销会有）")
    private String projectUrl;

    @ApiModelProperty("是否有多个项目")
    private Boolean multipleProjectsFlag;
}
