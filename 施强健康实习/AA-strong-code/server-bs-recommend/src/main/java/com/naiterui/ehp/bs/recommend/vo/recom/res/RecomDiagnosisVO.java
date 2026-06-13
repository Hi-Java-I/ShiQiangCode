package com.naiterui.ehp.bs.recommend.vo.recom.res;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class RecomDiagnosisVO implements Serializable {

    private static final long serialVersionUID = 4227224650285309728L;
    /**
     * 诊断id
     */
    private Long id;

    /**
     * 诊断名称
     */
    private String name;
}
