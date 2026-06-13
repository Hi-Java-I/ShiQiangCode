package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.exel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.annotation.ExcelPropertyCheck;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/23
 * Time: 10:50
 * @author Administrator
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAuthConfigExcel implements Serializable {

    @ApiModelProperty("合作类型")
    @ExcelProperty(value = "configType",index = 0)
    @ExcelPropertyCheck(required= true,checkNumber = true, checkEnum = true)
    private String configType;

    @ApiModelProperty("合作医院配置关联id")
    @ExcelProperty(value = "configId",index = 1)
    @ExcelPropertyCheck(required= true,checkNumber = true)
    private String configId;

    @ApiModelProperty("医院id")
    @ExcelProperty(value = "hospitalId",index = 2)
    @ExcelPropertyCheck(checkNumber = true)
    private String hospitalId;

    @ApiModelProperty("科室id")
    @ExcelProperty(value = "departmentId",index = 3)
    @ExcelPropertyCheck(checkNumber = true)
    private String departmentId;

    @ApiModelProperty("医生id")
    @ExcelProperty(value = "doctorId",index = 4)
    @ExcelPropertyCheck(checkNumber = true)
    private String doctorId;

    @ApiModelProperty("中台用户中心id")
    @ExcelPropertyCheck(required= true,checkNumber = true)
    @ExcelProperty(value = "ucUserId",index = 5)
    private String ucUserId;

    @ApiModelProperty("角色名称")
    @ExcelPropertyCheck(required= true,checkNumber = true)
    @ExcelProperty(value = "roleName",index = 6)
    private String roleName;
}
