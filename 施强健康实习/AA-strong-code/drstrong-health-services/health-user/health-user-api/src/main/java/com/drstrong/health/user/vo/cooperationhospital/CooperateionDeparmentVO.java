package com.drstrong.health.user.vo.cooperationhospital;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * 合作科室配置类
 * @author wuheng
 */
@Data
@ApiModel("合作科室配置类")
public class CooperateionDeparmentVO implements Serializable {


    private static final long serialVersionUID = -8945083559596226371L;

    @ApiModelProperty("页面路径")
    private String page;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("科室名称")
    private String departmentName;

    @ApiModelProperty("医院logo")
    private String hospitalLogo;
}
