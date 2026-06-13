package com.drstrong.health.common.dto.checklist;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ChecklistDTO {

    @ApiModelProperty(value = "检查单推送记录ID")
    private Long id;

    @ApiModelProperty(value = "指标列表")
    private List<ChecklistDetailDTO> checklistList;

    @ApiModelProperty(value = "编辑人姓名")
    private String editName;

}
