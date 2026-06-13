package com.naiterui.ehp.bs.doctor.request.workbench;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author chengliangliang
 */
@Data
public class BdSalesCommonRequest implements Serializable {
    /**
     * bd用户Id
     */
    @NotNull(message = "bd用户Id不能为空")
    private Long bdUcUserId;

    @NotNull(message = "月度类型不能为空(本月:5,上月:6)")
    private Integer monthType;
}
