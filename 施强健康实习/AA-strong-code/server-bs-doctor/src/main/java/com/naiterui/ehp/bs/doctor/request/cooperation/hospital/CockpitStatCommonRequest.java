package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 16:19
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CockpitStatCommonRequest implements Serializable {

    /**
     * 部门id
     */
    @Size(min = 1,message = "部门id集合至少需要一个元素")
    private List<Long> dept_id;

    /**
     * 合作模式
     */
    @NotNull(message = "合作模式不能为空")
    private Integer config_type;

    /**
     * 开始日期
     */
    @NotNull(message = "开始日期不能为空")
    private String startDate;

    /**
     * 结束日期
     */
    @NotNull(message = "结束日期不能为空")
    private String endDate;
}
