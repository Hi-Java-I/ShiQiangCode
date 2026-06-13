package com.naiterui.ehp.bs.cms.modules.file.vo;

import lombok.Data;

import java.util.Date;

/**
 * @author lx
 * @date 2023/1/3 16:55
 */
@Data
public class DoctorResourceFileVO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 文件类型：0banner轮播图
     */
    private Integer fileType;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 上传人姓名
     */
    private String createdByName;

    /**
     * 创建时间
     */
    private Date createdAt;
}
