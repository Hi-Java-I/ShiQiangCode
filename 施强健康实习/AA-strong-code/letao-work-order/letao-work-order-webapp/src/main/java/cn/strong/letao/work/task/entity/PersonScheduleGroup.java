package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 个人日程分组表
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("person_schedule_group")
public class PersonScheduleGroup extends MyBatisPlusBaseModel<PersonScheduleGroup> {

    private static final long serialVersionUID = 1L;

    /**
     * 分组名称
     */
    @TableField("group_name")
    private String groupName;

    /**
     * 分组标记（颜色）
     */
    @TableField("group_remark")
    private String groupRemark;

    /**
     * 机构id
     */
    @TableField("org_root_id")
    private Long orgRootId;

    @Override
    public Serializable pkVal() {
        return null;
    }

}
