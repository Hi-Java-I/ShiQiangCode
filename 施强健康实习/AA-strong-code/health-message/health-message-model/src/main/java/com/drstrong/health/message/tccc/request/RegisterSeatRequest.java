package com.drstrong.health.message.tccc.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2023/2/8 9:38
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterSeatRequest {
    /**
     * 用户ucUserId
     */
    @NotNull(message = "用户id不能为空")
    private Long ucUserId;

    /**
     * 用户角色：1患者、2医生、3销售bd、4医生助手
     */
    @NotNull(message = "用户角色不能为空")
    private Integer userRole;

    /**
     * 用户erpId
     */
    @NotBlank(message = "用户erpId不能为空")
    private String erpId;

    /**
     * 名字
     */
    @NotBlank(message = "名字不能为空")
    private String name;

    /**
     * 电话
     */
    @NotBlank(message = "电话不能为空")
    private String phone;

}
