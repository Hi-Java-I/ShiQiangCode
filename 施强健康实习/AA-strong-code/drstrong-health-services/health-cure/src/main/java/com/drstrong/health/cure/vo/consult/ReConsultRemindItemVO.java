package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2021/12/8 14:30
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ReConsultRemindItemVO {
    /**
     * 项目类型：1随访问卷
     */
    @ApiModelProperty("项目类型：1随访问卷")
    private Integer itemType;

    /**
     * 业务id
     */
    @ApiModelProperty("业务id")
    private Long businessId;

    /**
     * 业务名称
     */
    @ApiModelProperty("业务名称")
    private String businessName;

    /**
     * 业务扩展字段
     */
    @ApiModelProperty("如果是随访问卷，则为随访问卷url")
    private String businessExt;

}
