package com.drstrong.health.message.tccc.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lx
 * @date 2023/2/8 9:38
 */
@Data
public class InitRegisterSeatRequest {
    /**
     * 用户中心
     */
    @NotNull(message = "用户中心不能为空")
    private List<Long> ucUserIds;

    /**
     * 用户角色：1患者、2医生、3销售bd、4医生助手
     */
    @NotNull(message = "用户角色不能为空")
    private Integer userRole;

}
