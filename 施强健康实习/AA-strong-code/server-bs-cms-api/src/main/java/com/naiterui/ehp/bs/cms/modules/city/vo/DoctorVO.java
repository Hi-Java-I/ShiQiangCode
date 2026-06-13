package com.naiterui.ehp.bs.cms.modules.city.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DoctorVO
 * @since 2023/10/27
 */
@Data
@ApiModel(description = "医生信息")
public class DoctorVO implements Serializable {

    private static final long serialVersionUID = -5264715087053202569L;

    private Long id;

    private String name;

    private String departmentName;
    private String hospitalName;


}
