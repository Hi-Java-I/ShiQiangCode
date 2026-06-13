package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 锦旗发送消息卡片：（29006）
 *
 * @author xushaohua
 * @date 2022/8/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PennantRewardRecordMessage implements ImMessage {

    @ApiModelProperty("赠送锦旗记录id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pennantRewardRecordId;

    @ApiModelProperty("赠送人姓名")
    private String rewardName;

    @ApiModelProperty("赠送时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date rewardTime;

    @ApiModelProperty("赠送时间 yyyy/MM/dd HH:mm:ss")
    private String rewardTimeFormat;

    @ApiModelProperty("赠送内容")
    private String rewardContent;

    @ApiModelProperty("锦旗图片url")
    private String pennantUrl;

    @ApiModelProperty("锦旗文字图片url")
    private String pennantTextUrl;

    @ApiModelProperty("锦旗标题")
    private String pennantTitle;

    @ApiModelProperty("锦旗金额")
    private Integer pennantAmount;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

}
