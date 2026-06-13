package com.drstrong.health.uaa.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/6/20 9:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentEnv {

    private Date currentTime;

    private String env;
}
