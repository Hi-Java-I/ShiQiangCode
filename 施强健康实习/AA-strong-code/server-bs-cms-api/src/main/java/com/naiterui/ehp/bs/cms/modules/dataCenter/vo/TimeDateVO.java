package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Auther: lw
 * @Date: 2020/11/11
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeDateVO {
    /**
     * 开始时间
     */
    private LocalDateTime startDateTime;
    /**
     * 结束时间
     */
    private LocalDateTime endDateTime;
}