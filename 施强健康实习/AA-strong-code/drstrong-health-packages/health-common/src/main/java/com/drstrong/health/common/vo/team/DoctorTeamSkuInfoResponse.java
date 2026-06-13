package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ApiModel("医生团队数据-处方基本信息")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamSkuInfoResponse {

    @ApiModelProperty(value = "药品ID")
    private Long skuId;

//    @ApiModelProperty(value = "药品编码")
//    private String skuCode;

    @ApiModelProperty(value = "药品名称")
    private String skuName;

    @ApiModelProperty(value = "药品单价(分)")
    private Integer skuPrice;

    @ApiModelProperty(value = "药品数量")
    private Integer skuNum;

    @ApiModelProperty(value = "处方实例id(处方实例表(dr_medication_recom)id)")
    private Long instanceId;

    @ApiModelProperty(value = "处方实例编号(处方实例表(dr_medication_recom)serial_number)")
    private String instanceSn;
}
