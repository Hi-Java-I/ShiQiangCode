package com.drstrong.health.common.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @ClassName ChineseDays
 * @Description
 * @Author xuchenkang
 * @Date 2025/1/20 18:15
 */
@Data
public class ChineseDays implements Serializable {
    private static final long serialVersionUID = 202501201816523523L;
    public Map<String, String> holidays;
    public Map<String, String> workdays;
    public Map<String, String> inLieuDays;
}
