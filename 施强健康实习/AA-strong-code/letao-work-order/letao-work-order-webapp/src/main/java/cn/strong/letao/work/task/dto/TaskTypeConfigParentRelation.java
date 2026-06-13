package cn.strong.letao.work.task.dto;

import lombok.Data;

/**
 * 任务类型配置信息
 * @author szz
 * @date 2023/6/19 17:45
 */
@Data
public class TaskTypeConfigParentRelation {

    /**
     * 类型父级ID
     */
    private Long id;

    /**
     * 任务类型名称
     */
    private String name;

    /**
     * appId
     */
    private String appId;

    /**
     * 类型ID
     */
    private Long subId;

}
