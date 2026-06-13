package com.naiterui.ehp.bs.cms.modules.excel.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description:
 * @Version: 1.0
 */
@Data
public class ExportInfoDTO {

    private List<?> list;

    private String errorMsg;

    private Integer code;

    private String url;

    public ExportInfoDTO(List<?> list, Integer code) {
        this.list = list;
        this.code = code;
    }

    public ExportInfoDTO(String errorMsg, Integer code) {
        this.errorMsg = errorMsg;
        this.code = code;
    }

    public ExportInfoDTO(Integer code, String url) {
        this.url = url;
        this.code = code;
    }

    public ExportInfoDTO() {

    }


    public static ExportInfoDTO success(List<?> list) {
        return new ExportInfoDTO(list, 0);
    }

    public static ExportInfoDTO fail(String errorMsg) {
        return new ExportInfoDTO(errorMsg, -1);
    }

    public static ExportInfoDTO success(String url) {
        return new ExportInfoDTO(0, url);
    }
}
