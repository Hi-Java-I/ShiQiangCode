package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/22
 * Time: 9:51
 * @author Administrator
 */
@Data
public class UserAuthDataConfigRequest implements Serializable {

    @NotNull(message = "合作模式不能为空")
    private Integer configType;

    @NotNull(message = "合作医院配置表关联id不能为空")
    private Long configId;

    /**
     * 中台用户id
     */
    @NotNull(message = "中台用户id不能为空")
    private Long ucUserId;

    /**
     * 医院id
     */
    @NotNull(message = "合作医院id不能为空")
    private Long hospitalId;

    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private Long doctorId;

}
