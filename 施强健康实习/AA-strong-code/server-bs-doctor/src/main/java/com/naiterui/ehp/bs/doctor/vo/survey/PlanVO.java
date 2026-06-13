package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 随访计划列表信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午3:36
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanVO implements Serializable {
    private static final long serialVersionUID = 5300097952805417044L;

    @ApiModelProperty(value = "随访计划ID")
    private Long id;
    @ApiModelProperty(value = "计划名称")
    private String name;

}
