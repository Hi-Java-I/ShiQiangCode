package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhangzhenwu
 * @description
 * @since 2025/10/17
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryCustomerBusinessRelationTagReq implements Serializable {

    @ApiModelProperty("ID 主键")
    private Long id;

    @ApiModelProperty("业务类型1：拜访")
    private Integer businessType;

    @ApiModelProperty("业务id")
    private Long businessId;

    @ApiModelProperty("业务ids")
    private List<Long> businessIds;

    @ApiModelProperty("客户id")
    private Long customerId;

    @ApiModelProperty("标签编号")
    private List<Long> customerIds;

    @ApiModelProperty("客户sn")
    private String customerSn;

    @ApiModelProperty("客户sn列表")
    private List<String> customerSns;

    @ApiModelProperty("标签编号")
    private List<String> tagCodes;

    @ApiModelProperty("创建开始时间")
    private Date createdStartTime;

    @ApiModelProperty("创建结束时间")
    private Date createdEndTime;

}
