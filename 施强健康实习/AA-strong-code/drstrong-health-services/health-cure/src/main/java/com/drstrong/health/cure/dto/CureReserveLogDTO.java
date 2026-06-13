package com.drstrong.health.cure.dto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
*
*  @author wuheng
*/
@Data
@Slf4j
@Accessors(chain = true)
@Builder
public class CureReserveLogDTO implements Serializable {

    private static final long serialVersionUID = 1731547276083L;

    /**
    * 预约单id
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "预约单id")
    @NotNull(message = "预约单id不能为空")
    private Long reserveId;

    /**
    * 预约单与线下挂号是否一致 0 不一致  1 一致
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "预约单与线下挂号是否一致 0 不一致  1 一致")
    @Range(min = 0, max = 1)
    @NotNull(message = "预约一致标识不能为空")
    private Integer reserveDataFlag;

    /**
    * 新预约日期
    * isNullAble:1
    */
    @ApiModelProperty(value = "新预约日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date newResereDate;

    /**
    * 1 上午 2下午
    * isNullAble:1
    */
    @ApiModelProperty(value = "1 上午 2下午")
    private Integer newRevisitDateType;

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本 未填写")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

}
