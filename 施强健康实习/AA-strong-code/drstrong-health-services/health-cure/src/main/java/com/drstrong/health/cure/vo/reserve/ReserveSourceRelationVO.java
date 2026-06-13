package com.drstrong.health.cure.vo.reserve;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Slf4j
public class ReserveSourceRelationVO {

    @ApiModelProperty(value = "预约单ID")
    private Long reserveId;

    @ApiModelProperty(value = "预约订单号")
    private String reserveSn;

    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
    private Integer businessType;

    @ApiModelProperty(value = "业务源ID")
    private String businessId;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "当为处方时：处方类型：1 西药处方 2 中药处方")
    private Integer businessTypeDetail;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

}
