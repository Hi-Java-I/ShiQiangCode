package com.drstrong.health.user.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName DoctorUpdatePinyinDOT
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/14 14:13
 */
@Data
public class DoctorUpdatePinyinDTO implements Serializable {
    private static final long serialVersionUID = 202504141414523523L;

    private List<Long> doctorIdList;
}
