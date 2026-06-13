package com.drstrong.health.user.domain.source;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/6/14 19:02
 */
@Data
public class JumpProjectOrDoctorInfo {
    // 跳转标识：0-跳转到推荐医生列表 1-跳转到三方群 2- 跳首页
    private Integer jumpProjectFlag = 0;

    private Integer source;

    private Long ucDoctorId;
}
