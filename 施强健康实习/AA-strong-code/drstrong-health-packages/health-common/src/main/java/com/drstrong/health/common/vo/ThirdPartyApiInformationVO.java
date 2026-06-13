package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/4/1 13:58
 * @ClassName: ThirdPartyApiInformationVO
 * @Description : 第三方信息VO类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyApiInformationVO {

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


}

