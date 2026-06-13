package com.drstrong.health.message.model.response.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/12/15 11:30
 * @ClassName: AnalyzeDTO
 * @Description : 解析链接DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnalyzeDTO {

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    /**
     * @see com.drstrong.health.message.enums.AnalyzeEnum
     */
    @ApiModelProperty(value = "业务类型，1-电话咨询/视频咨询")
    private Integer businessType;

    @ApiModelProperty("医生ID")
    private Long doctorId;
}
