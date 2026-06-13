package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lx
 * @date 2021/12/8 14:30
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ReConsultRemindVO {

    @ApiModelProperty("提醒天数")
    private Integer remindDays;

    @ApiModelProperty("提醒内容")
    private String remindContent;

    @ApiModelProperty("复诊模板id")
    private Long templateId;

    @ApiModelProperty("复诊项目")
    private List<ReConsultRemindItemVO> items;

}
