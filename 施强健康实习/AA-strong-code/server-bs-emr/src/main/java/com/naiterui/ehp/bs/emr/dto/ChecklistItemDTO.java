package com.naiterui.ehp.bs.emr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistItemOptionVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 随访量表问题选项表
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistItemDTO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "指标ID")
    private Long itemId;
    
    @ApiModelProperty(value = "指标名称")
    private String itemName;

    @ApiModelProperty(value = "问题类型: 0整数，1小数，2日期，3单行文本，4 多行文本 5 单选框")
    private Integer itemType;

    @ApiModelProperty(value = "选项下标")
    private Integer valueSort;
    
    @ApiModelProperty(value = "答案详情")
    private String valueDetail;


}