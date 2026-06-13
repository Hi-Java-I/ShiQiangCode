package com.drstrong.health.common.enums;

public interface IBaseResult {
    /**
     * 返回状态码
     *
     * @return
     */
    String getCode();

    /**
     * 获取返回信息
     *
     * @return
     */
    String getMessage();
}
