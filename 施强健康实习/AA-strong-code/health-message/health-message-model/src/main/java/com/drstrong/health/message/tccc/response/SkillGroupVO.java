package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/8
 */
@Data
@ApiModel("通话前保存通话业务信息技能组响应VO")
public class SkillGroupVO {

    @ApiModelProperty("技能组ID")
    private String skillGroupId;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("通话记录主键ID")
    private Long cdrId;

    @ApiModelProperty("头像")
    private String headUrl;

    public SkillGroupVO(String skillGroupId, String phone, Long cdrId, String headUrl) {
        this.skillGroupId = skillGroupId;
        this.phone = phone;
        this.cdrId = cdrId;
        this.headUrl = headUrl;
    }
}
