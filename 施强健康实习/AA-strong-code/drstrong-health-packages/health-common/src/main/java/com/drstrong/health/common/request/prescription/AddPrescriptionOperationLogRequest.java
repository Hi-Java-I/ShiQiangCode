package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddPrescriptionOperationLogRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "业务类型 1 推荐处方 2 协定方")
    private Integer businessType;

    @ApiModelProperty(value = "操作类型 1:新增 2:编辑 3:删除 4：使用 5：不使用 6：审核")
    private Integer operateType;

    @ApiModelProperty(value = "操作行为")
    private String operateAction;

    @ApiModelProperty(value = "操作内容")
    private String operateContent;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

}
