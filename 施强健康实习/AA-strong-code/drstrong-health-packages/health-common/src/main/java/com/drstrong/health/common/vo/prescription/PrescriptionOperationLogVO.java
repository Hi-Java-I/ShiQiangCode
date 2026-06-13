package com.drstrong.health.common.vo.prescription;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


@Data
@ApiModel(value = "操作日志分页出参")
public class PrescriptionOperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "操作类型 1:新增 2:编辑 3:删除 4：使用 5：不使用 6：审核")
    private Integer operateType;

    @ApiModelProperty(value = "操作类型STR")
    private String operateTypeStr;

    @ApiModelProperty(value = "操作行为")
    private String operateAction;

}
