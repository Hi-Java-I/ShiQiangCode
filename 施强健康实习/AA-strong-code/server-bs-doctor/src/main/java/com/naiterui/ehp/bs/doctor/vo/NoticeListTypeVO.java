package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 公告列表类型
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "NoticeListTypeVO", description = "公告列表类型")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeListTypeVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;
    /**
     * 行业新闻
     */
    public static final long NOTICETYPE_NEW = 1;
    /**
     * 医生学院
     */
    public static final long NOTICETYPE_DOCTOR = 2;
    /**
     * 系统公告
     */
    public static final long NOTICETYPE_SYSTEM = 3;
    /**
     * 系统通知
     */
    public static final long NOTICETYPE_DYNAMIC = 4;
    /**
     * 随访结果通知
     */
    public static final long FOLLOWUP_CALLBACK = 5;

    @ApiModelProperty(value = "类型：1：行业新闻，2：医生学院，3：系统公告，4：系统通知，5：随访结果通知")
    private Long noticeType;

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

}
