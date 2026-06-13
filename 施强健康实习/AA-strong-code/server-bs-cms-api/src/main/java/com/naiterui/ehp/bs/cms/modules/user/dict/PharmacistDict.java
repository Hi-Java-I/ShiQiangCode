package com.naiterui.ehp.bs.cms.modules.user.dict;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.naiterui.ehp.bs.cms.common.json.BaseDict;

import lombok.Getter;

/**
 * <pre>
 *      药师字典
 * </pre>
 *
 * @author 王泽浩
 * @date 2019/9/6 10:25 上午
 * @since 1.0.0
 */
@Getter
public enum PharmacistDict implements BaseDict {

    /**
     * 性别
     */
    GENDER("pharmacist_gender", Collections.unmodifiableMap(new HashMap<Object, String>() {
        private static final long serialVersionUID = 3555888735273568773L;

        {
            this.put(0, "未知");
            this.put(1, "男");
            this.put(2, "女");
        }
    })),

    /**
     * 性别
     */
    TITLE("pharmacist_title", Collections.unmodifiableMap(new HashMap<Object, String>() {
        private static final long serialVersionUID = -7694214350193917212L;

        {
            this.put(1L, "药士");
            this.put(2L, "药师");
            this.put(3L, "主管药师");
            this.put(4L, "副主任药师");
            this.put(5L, "主任药师");
        }
    }));

    PharmacistDict(String key, Map<Object, String> value) {
        this.key = key;
        this.value = value;
    }

    private String key;

    private Map<Object, String> value;

}
