package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.naiterui.ehp.bs.cms.common.enums.OperateTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/2/8
 */
@Data
@ApiModel(value = "操作日志分页出参")
public class OperationLogListVO {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "操作类型 1:新增 2:编辑 3:删除 4：使用 5：不使用 6：审核")
    private Integer operateType;

    @ApiModelProperty(value = "操作类型STR")
    private String operateTypeStr;

    @ApiModelProperty(value = "操作行为")
    private String operateAction;

    public String getOperateTypeStr() {
        return OperateTypeEnum.getMsgByCode(operateType);
    }
}
