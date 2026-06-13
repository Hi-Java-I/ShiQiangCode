package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 健康档案相关 文件表
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("phr_file")
public class PhrFile extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 业务Id
     */
    private Long businessId;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 业务类型 1检查单
     */
    private Integer businessType;

    /**
     * 备注
     */
    private String remark;

}
