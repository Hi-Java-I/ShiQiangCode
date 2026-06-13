package com.drstrong.health.file.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/4/20 17:30
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ByteUploadRequest {
    /**
     * 上传文件类型
     */
    private Integer type;

    /**
     * 文件自定义路劲参数
     */
    private Object[] obj;

    /**
     * 文件后缀名称
     */
    private String filePostfix;

    /**
     * 数据
     */
    private byte[] data;


    private List<String> imgBase64List;
}
