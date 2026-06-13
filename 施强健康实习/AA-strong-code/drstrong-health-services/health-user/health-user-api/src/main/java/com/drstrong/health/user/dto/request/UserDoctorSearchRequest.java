package com.drstrong.health.user.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024/06/07
 */
@Data
@NoArgsConstructor
public class UserDoctorSearchRequest {

    @NotEmpty(message = "医生ID不能为空")
    private List<Long> doctorIds;

    @NotNull(message = "绑定状态不能为空")
    private Integer udStatus;

}
