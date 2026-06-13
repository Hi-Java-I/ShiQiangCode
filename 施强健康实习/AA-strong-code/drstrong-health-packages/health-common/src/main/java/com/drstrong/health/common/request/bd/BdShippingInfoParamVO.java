package com.drstrong.health.common.request.bd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @author liuyi
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdShippingInfoParamVO {

    @ApiModelProperty("地址ID")
    private Long shippingInfoId;
    @ApiModelProperty("收货人")
    private String receiver;
    @ApiModelProperty("用户中心id")
    private String ucUserId;
    @ApiModelProperty("手机号")
    private String phone;
    @ApiModelProperty("省")
    private String province;
    @ApiModelProperty("市")
    private String city;
    @ApiModelProperty("区县")
    private String county;
    @ApiModelProperty("详细地址")
    private String addr;
    @ApiModelProperty("城市ID")
    private Long cityId;
    @ApiModelProperty("邮编")
    private String zipcode;
    @ApiModelProperty("默认地址(0:否, 1:是)")
    private Integer defaultAddr;
    @ApiModelProperty(value = "地址簿来源(0患者 1BD)")
    private Integer addSource;

    public String getFullAddress() {
        if (this.province == null && this.city == null && this.county == null && this.addr == null) {
            return null;
        }
        return this.province + this.city + this.county + this.addr;
    }
}
