package com.drstrong.health.common.vo.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AbnormalVO {

    public final static String PSYCHOLOGICAL_NAME = "心理健康和睡眠问题";
    public final static String REPRODUCTION_NAME = "生殖问题";
    public final static String HEALTH_NAME = "健康";
    public final static String ZYNX_LEVEL = "填写问卷患者数";
    public final static String GNQ_LEVEL_MILD = "轻度";
    public final static String GNQ_LEVEL_MODERATE = "中度";
    public final static String GNQ_LEVEL_SERIOUS = "重度";

    @ApiModelProperty("程度")
    private String level;

    @ApiModelProperty("患者诊断名/诊断组名")
    private String groupName;

    @ApiModelProperty("数量")
    private Integer cnt;
}
