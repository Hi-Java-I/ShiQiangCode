package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 *
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class TaskTypeConfig extends MyBatisPlusBaseModel<TaskTypeConfig> {

    private static final long serialVersionUID = 1L;

    /**
     * 任务类型名称
     */
    private String name;
    /**
     * 业务编码
     */
    private String businessCode;

    /**
     * 任务标签类别（待办、日程）
     */
    private Integer tagType;

    /**
     * 路由信息
     */
    private String url;

    /**
     * 多端路由信息
     */
    private String urls;

    /**
     * 机构ID
     */
    private Long orgRootId;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 父节点ID
     */
    private Long parentId;
    /**
     * 图标地址
     */
    private String iconUrl;

    public TaskTypeConfig() {

    }

    public TaskTypeConfig(String name, String businessCode, Integer tagType, String url, Long orgRootId, String appId, Long parentId, String iconUrl) {
        this.name = name;
        this.businessCode = businessCode;
        this.tagType = tagType;
        this.url = url;
        this.orgRootId = orgRootId;
        this.appId = appId;
        this.parentId = parentId;
        this.iconUrl = iconUrl;
    }

    public TaskTypeConfig(String name, String businessCode, Integer tagType, String url, String urls, Long orgRootId, String appId, Long parentId, String iconUrl) {
        this.name = name;
        this.businessCode = businessCode;
        this.tagType = tagType;
        this.url = url;
        this.urls = urls;
        this.orgRootId = orgRootId;
        this.appId = appId;
        this.parentId = parentId;
        this.iconUrl = iconUrl;
    }

}
