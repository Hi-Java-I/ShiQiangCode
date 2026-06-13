package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import lombok.Data;

import java.io.Serializable;

/**
 * 中药材
 */
@Data
public class ChineseMedicine implements Serializable {

    private static final long serialVersionUID = 3235565300586294512L;
    private Long id;
    private String code;
    private String name;

}
