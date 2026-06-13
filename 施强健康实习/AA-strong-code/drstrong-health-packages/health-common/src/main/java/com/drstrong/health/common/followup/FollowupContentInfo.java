package com.drstrong.health.common.followup;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.util.Date;

@Data
@Accessors(chain = true)
public class FollowupContentInfo {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务类型（参考随访内容业务类型fuBusinessType）：1-电话 2-短信 3-随访量表 4-检查单 5-疗效跟踪 6-复诊提醒 7-满意度调查 8-用药指导 9-入院宣教 10-检查宣教 11-术前宣教",required = true)
    private Integer businessType;

    @ApiModelProperty(value = "业务子类型（用于一些特殊情况，需要再次细分类型，例如当businessType=3量表时，该字段的含义是量表类型，参考ScaleCenterTypeEnum）", required = false)
    private Integer subBusinessType;

    @ApiModelProperty(value = "业务ID, 量表就是量表ID 检查单是checklistId  疗效跟踪为子随访表ID 复诊提醒为空",required = false)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long businessId;

    @ApiModelProperty(value = "业务名：随访量表、复诊提醒、疗效跟踪、检查检验单",required = true)
    @NotEmpty(message = "随访内容业务名不能为空")
    private String businessName;

    @ApiModelProperty(value = "随访量表时为未填写的量表url",required = false)
    private String businessUrl;

    @ApiModelProperty(value = "是否提交：0-未提交 1-已提交",required = false)
    private Integer commitFlag;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "提交时间", required = false)
    private Date commitTime;

    @ApiModelProperty(value = "随访结果：随访量表(发送后和填写后都是url，surveySendId可从url中截取最后一串数字)，检查单结果为检查单的ID，疗效跟踪结果为得分，复诊提醒暂无结果", required = false)
    private String result;

    @ApiModelProperty(value = "提交人类型：0-系统  1-患者 2-医生  3-BD 4-健管 5 合作医院 6 cms", required = false)
    private Integer commitAccountType;

    @ApiModelProperty(value = "提交人用户中心ID", required = false)
    private Long commitUserId;

    @ApiModelProperty(value = "提交人姓名", required = false)
    private String commitUserName;

    @ApiModelProperty(value = "扩展字段：随访量表时为量表名称、复诊提醒为文案内容、疗效跟踪为msgId", required = false)
    private String extra;

}
