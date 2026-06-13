package com.naiterui.ehp.bs.doctor.prodocl;

import java.io.Serializable;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;

/**
 * 公共对外包装类
 * @author fanjd
 * @since 1.0.0
 */
public class CommonNotice implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5886231862465223377L;

    public String toJson(Object obj) {
        try {
            return JacksonMapper.toJson(obj);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
