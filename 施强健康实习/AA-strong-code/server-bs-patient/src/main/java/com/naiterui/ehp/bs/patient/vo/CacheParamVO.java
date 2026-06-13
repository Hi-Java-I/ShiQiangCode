package com.naiterui.ehp.bs.patient.vo;

import java.io.Serializable;
import java.util.List;

public class CacheParamVO<T> implements Serializable {

    private static final long serialVersionUID = 796818439261343271L;
    /**
     * 省列表（含各级城市信息）
     */
    private List<T> list;
    /**
     * 版本号
     */
    private long version;

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

}
