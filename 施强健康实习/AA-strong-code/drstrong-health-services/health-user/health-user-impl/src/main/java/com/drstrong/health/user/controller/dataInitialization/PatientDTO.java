package com.drstrong.health.user.controller.dataInitialization;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/22
 */
@Data
public class PatientDTO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 身份证号
     */
    private String idCard;


    private Integer flag;
}
