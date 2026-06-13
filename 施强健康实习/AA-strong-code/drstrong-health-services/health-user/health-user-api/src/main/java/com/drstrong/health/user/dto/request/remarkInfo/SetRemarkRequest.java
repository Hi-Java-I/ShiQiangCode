package com.drstrong.health.user.dto.request.remarkInfo;

import com.drstrong.health.common.enums.AccountTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/8/8
 */
@Data
@ApiModel(value = "SetRemarkRequest", description = "设置备注请求参数")
public class SetRemarkRequest {

    @ApiModelProperty("备注人id")
    private Long remarkId;

    @ApiModelProperty("备注人类别：1-BD，2-协同备注/健管,3-医生辅助账号")
    private Integer remarkPersonType;

    @ApiModelProperty("被备注人id")
    private Long beRemarkId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("被备注人用户中心id")
    private Long beRemarkUcUserId;

    @ApiModelProperty("备注内容")
    private String beRemarkContent;

    @ApiModelProperty("被备注内容类别：1-名称，2-其他，3-协同备注名称")
    private Integer beRemarkType;

    @ApiModelProperty("被备注人类别：1-患者，2-医生")
    private Integer beRemarkPersonType;

    @ApiModelProperty("扩展字段：bd/医助给患者备注时，为医生用户中心id")
    private Long businessId;

    @ApiModelProperty("角色字段 临时调用")
    private Integer role = AccountTypeEnum.ASSISTANT.getValue();

    @ApiModelProperty("备注创建时间")
    private Date changedAt;

}
