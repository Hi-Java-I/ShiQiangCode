package com.drstrong.health.cure.dto;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/6
 */
@Data
public class ReserveCountDTO {


    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期
     */
    private Integer reserveState;

    private Integer count;

}
