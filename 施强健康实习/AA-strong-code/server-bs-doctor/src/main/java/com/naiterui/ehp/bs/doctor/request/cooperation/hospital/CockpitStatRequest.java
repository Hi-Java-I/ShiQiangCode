package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 11:55
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CockpitStatRequest implements Serializable {

    /**
     * 医院id
     */
    @NotNull(message = "医院id不能为空")
    private String hospital_id;

    /**
     * 部门id
     */
    @NotNull(message = "部门id不能为空")
    private String dept_id;

    /**
     * 合作模式
     */
    @NotNull(message = "合作模式不能为空")
    private String config_type;

    /**
     * 开始日期
     */
    @NotNull(message = "开始时间不能为空")
    private String startDate;

    /**
     * 结束日期
     */
    @NotNull(message = "结束时间不能为空")
    private String endDate;

}
