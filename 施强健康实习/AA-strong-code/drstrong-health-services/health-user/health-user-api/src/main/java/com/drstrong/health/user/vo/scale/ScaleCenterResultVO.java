package com.drstrong.health.user.vo.scale;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/10/16 14:52
 * @ClassName: ScaleCenterResultVO
 * @Description : 量表结果VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterResultVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("量表ID（中台量表中心模板）")
    private Long scaleId;

    @ApiModelProperty("量表类型，1-健康老随访量表，2-中台量表中心，3-项目量表")
    private Integer scaleType;

    @ApiModelProperty("量表名称")
    private String scaleName;

    @ApiModelProperty("量表自拟标题")
    private String selfDesignName;

    @ApiModelProperty("发送人类型")
    private Integer sendUserType;

    @ApiModelProperty("发送人用户ID")
    private Long sendUserId;

    @ApiModelProperty("填写人类型")
    private Integer writingUserType;

    @ApiModelProperty("填写人用户ID")
    private Long writingUserId;

    @ApiModelProperty("填写人就诊人ID")
    private Long writingProfileId;

    @ApiModelProperty("填写人就诊人名称")
    private String writingProfileName;

    @ApiModelProperty("填写量表结果ID")
    private Long scaleResultId;

    @ApiModelProperty("填写量表状态")
    private Integer scaleStatus;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendAt;

    @ApiModelProperty("填写时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date writingAt;
}
