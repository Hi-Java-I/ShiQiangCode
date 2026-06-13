package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.CmsCity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 省市区表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cms_city")
@SourceTable(CmsCity.class)
public class HaiNanCopyCmsCity extends Model<HaiNanCopyCmsCity> {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.NONE)
    private Integer id;

    /**
     * 省 市 区  名称
     */
    private String name;

    /**
     * 省市区全名
     */
    private String fullName;

    /**
     * 类型:0:全国 1:省 2;市 3:区
     */
    private Integer type;

    /**
     * 父类ID
     */
    private Integer parentId;

    /**
     * 是否有效0无效，1有效
     */
    private Integer available;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 版本号
     */
    private Integer version;

    private String parentName;

    /**
     * 直辖市  0：不是；1：是
     */
    private Integer municipality;

    /**
     * 权重 0：默认权重
     */
    private Integer weight;

    /**
     * 是否热门城市 0：否 1：是 用于代发货项目
     */
    private Integer hot;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
