package com.drstrong.health.assistant.model.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("医生名单入参类")
@Validated
public class DoctorListDTO {

    @ApiModelProperty(value = "名单id ")
    private Long id;

    @ApiModelProperty(value = "0 销售黑名单 2 健管 ")
    private Integer listType;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生用户中心id")
    private Long doctorId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生名字")
    private String doctorName;

    /**
     * 操作人id
     */
    private Long operationId;

    /**
     * 操作内容
     */
    private String operationLog;


    private Integer pageSize;

    private Integer currPage;
}
