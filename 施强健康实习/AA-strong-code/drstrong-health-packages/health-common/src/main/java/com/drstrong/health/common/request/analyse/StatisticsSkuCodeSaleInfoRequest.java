package com.drstrong.health.common.request.analyse;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
public class StatisticsSkuCodeSaleInfoRequest {

    @ApiModelProperty("skuCodes")
    @NotEmpty(message = "skuCodes不能为空")
    private List<String> skuCodes;

    @ApiModelProperty("开始时间")
    @NotEmpty(message = "startTime不能为空")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("结束时间")
    @NotEmpty(message = "endTime不能为空")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

}
