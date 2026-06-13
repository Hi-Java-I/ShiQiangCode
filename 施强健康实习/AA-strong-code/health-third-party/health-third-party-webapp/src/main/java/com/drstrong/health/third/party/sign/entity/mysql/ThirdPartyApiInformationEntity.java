package com.drstrong.health.third.party.sign.entity.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@TableName("third_party_api_information")
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyApiInformationEntity {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "第三方名称")
    private String thirdPartyName;

    @ApiModelProperty(value = "第三方编码（唯一）")
    private String thirdPartyCode;

    @ApiModelProperty(value = "第三方公钥")
    private String thirdPartyApiKey;

    @ApiModelProperty(value = "第三方私钥")
    private String thirdPartyApiSecret;

    /**
     * @see com.drstrong.health.third.party.enums.ThirdPartyEnum
     */
    @ApiModelProperty(value = "第三方平台标识")
    private Integer thirdPartyFlag;

    @ApiModelProperty(value = "是否启用 1：启用，0：未启用")
    private Integer thirdPartyEnable;

    @ApiModelProperty(value = "允许访问的URI")
    private String uriPattern;

    @ApiModelProperty(value = "失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    @ApiModelProperty(value = "备注")
    private String remarks;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @ApiModelProperty(value = "修改人")
    private Long changedBy;

    @ApiModelProperty(value = "是否删除（0：未删除，1：删除）")
    private Integer delFlag;

    @ApiModelProperty(value = "创建时间")
    private String createdAt;

    @ApiModelProperty(value = "修改时间")
    private String changedAt;


}
