package com.drstrong.health.user.domain.erp;

import cn.strong.erp.query.model.Staff;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ErpStaff extends Staff implements Serializable {
    private static final long serialVersionUID = 6558778033119264525L;
    @ApiModelProperty("员工状态, 01:实习生,02:带训期,03:试用期,04:已转正,07:兼职,10:外包,98:拟离职,99:离职")
    private Integer stuffState;
    @ApiModelProperty("入职日期")
    private Date hireDate;
    @ApiModelProperty("转正日期")
    private Date regularDate;
    @ApiModelProperty("离职日期")
    private Date leaveDate;
    @ApiModelProperty("是否删除")
    private Boolean flag;
    @ApiModelProperty("是否主岗")
    private Boolean isMain;
    @ApiModelProperty(
            value = "角色权重",
            hidden = true
    )
    private Integer weight;
}
