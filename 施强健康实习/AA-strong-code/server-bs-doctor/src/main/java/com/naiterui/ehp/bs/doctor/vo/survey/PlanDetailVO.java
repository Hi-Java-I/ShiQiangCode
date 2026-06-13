package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import org.apache.commons.lang3.builder.ToStringBuilder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 随访计划详细信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午3:40
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlanDetailVO implements Serializable {
    private static final long serialVersionUID = -1173010109366779010L;

    @ApiModelProperty(value = "随访计划ID")
    private Long id;
    @ApiModelProperty(value = "计划名称")
    private String name;
    @ApiModelProperty(value = "问卷ID")
    private Long surveyId;
    @ApiModelProperty(value = "问卷名称")
    private String surveyName;
    @ApiModelProperty(value = "问卷ID List")
    private List<Long> surveyIdList;
    @ApiModelProperty(value = "问卷名称列表")
    private List<String> surveyNameList;
    @ApiModelProperty(value = "类型（1、问诊结束；2、药品签收）")
    private Integer type;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "计划时间信息")
    private List<Integer> days;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
