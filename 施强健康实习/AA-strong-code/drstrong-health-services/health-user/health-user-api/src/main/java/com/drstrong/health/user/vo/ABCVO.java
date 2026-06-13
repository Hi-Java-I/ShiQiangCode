package com.drstrong.health.user.vo;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/9/20 13:56
 * @ClassName: ABCVO
 * @Description : 由于没有bp的包，因此自己创建一个通用的ABCVO类
 */
public class ABCVO<T> {
    private String key;
    private List<T> voList;

    public ABCVO() {
    }

    public String getKey() {
        return this.key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<T> getVoList() {
        return this.voList;
    }

    public void setVoList(List<T> voList) {
        this.voList = voList;
    }
}
