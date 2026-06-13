package com.naiterui.ehp.bs.doctor.vo.log;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName SaveLoginVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/17 9:49
 */
@Data
public class SaveLoginVO implements Serializable {
    private static final long serialVersionUID = 202504170949523523L;

    private String name;

    private Long doctorId;
}
