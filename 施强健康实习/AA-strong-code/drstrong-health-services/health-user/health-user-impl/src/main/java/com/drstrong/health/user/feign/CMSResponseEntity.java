package com.drstrong.health.user.feign;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 返回数据
 */
@Getter
@Setter
@ToString
public class CMSResponseEntity<T> implements java.io.Serializable {
    private static final long serialVersionUID = 5840782391054671990L;

    private int code;

    private String msg;

    private T data;

    private CMSResponseEntity() {
        this.code = 0;
        this.msg = "success";
    }

    private CMSResponseEntity(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static CMSResponseEntity error() {
        return CMSResponseEntity.error("未知异常，请联系管理员");
    }

    public static <T> CMSResponseEntity<T> error(String msg) {
        return CMSResponseEntity.error(500, msg, null);
    }

    public static <T> CMSResponseEntity<T> error(int code, String msg) {
        return CMSResponseEntity.error(code, msg, null);
    }

    public static <T> CMSResponseEntity<T> error(int code, String msg, T data) {
        return new CMSResponseEntity<>(code, msg, data);
    }

    public static <T> CMSResponseEntity<T> ok() {
        return CMSResponseEntity.ok(null);
    }

    public static <T> CMSResponseEntity<T> ok(T data) {
        CMSResponseEntity<T> CMSResponseEntity = new CMSResponseEntity<>();
        CMSResponseEntity.setData(data);
        return CMSResponseEntity;
    }

}
