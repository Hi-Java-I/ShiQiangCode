package com.naiterui.ehp.bs.cms.modules.file.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 医生端资源文件
 * </p>
 *
 * @author lx
 * @since 2023-01-03
 */
@Data
@TableName("doctor_resource_file")
public class DoctorResourceFile implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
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

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;

}
