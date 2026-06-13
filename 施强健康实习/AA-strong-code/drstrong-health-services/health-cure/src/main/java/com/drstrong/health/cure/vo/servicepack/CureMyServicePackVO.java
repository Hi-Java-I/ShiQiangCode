package com.drstrong.health.cure.vo.servicepack;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 我的权益VO
 *
 * @author xialiang
 * @Description
 * @date Created in 15:24 2021/9/7
 */
@Data
@Builder
@ApiModel
public class CureMyServicePackVO {
    @ApiModelProperty("到期时间")
    @JsonFormat(pattern = "yyyy.MM.dd")
    private Date expiredDate;
    @ApiModelProperty("服务详情 key为服务类型 CONSULT_SERVICE: 问诊服务 RESERVE_SERVICE: 预约服务 CHECK_SERVICE: 检查服务 ")
    private Map<String, List<CureServiceVO>> cureServiceVOS;
}
