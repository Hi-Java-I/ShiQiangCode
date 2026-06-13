package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/19
 * Time: 11:14
 * @author Administrator
 */
@Data
public class UserLoginRequest implements Serializable {

    /**
     * 当前的用户id
     */
    @NotNull(message = "用户id不能为空")
    private Long ucUserId;

    /**
     * 机构id
     */
    @NotNull(message = "机构id不能为空")
    private Long orgId;
}
