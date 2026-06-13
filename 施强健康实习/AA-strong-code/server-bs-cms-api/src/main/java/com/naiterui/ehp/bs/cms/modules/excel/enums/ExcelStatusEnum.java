package com.naiterui.ehp.bs.cms.modules.excel.enums;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-05
 * @Description: 文件状态枚举
 */
public enum ExcelStatusEnum {

    /**
     * 下载中
     */
    IN_PROGRESS(0, "下载中"),
    /**
     * 已完成
     */
    COMPLETED(1, "已完成"),
    /**
     * 文件过期
     */
    OVERDUE(2, "文件过期"),
    /**
     * 失败
     */
    FAILED(3, "失败");

    private Integer code;

    private String statusName;

    ExcelStatusEnum(Integer code, String statusName) {
        this.code = code;
        this.statusName = statusName;
    }

    public Integer getCode() {
        return code;
    }

    public String getStatusName() {
        return statusName;
    }

    public static ExcelStatusEnum getByCode(Integer code) {
        for (ExcelStatusEnum statusEnum : ExcelStatusEnum.values()) {
            if (statusEnum.getCode().equals(code)) {
                return statusEnum;
            }
        }
        return null;
    }


}
