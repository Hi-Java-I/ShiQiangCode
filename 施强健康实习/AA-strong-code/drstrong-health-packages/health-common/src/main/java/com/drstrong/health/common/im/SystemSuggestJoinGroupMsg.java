package com.drstrong.health.common.im;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @title 复诊预约优化二期
 * @description 50400 建议患者入组系统消息
 * @author liping
 * @create 2023/9/8
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemSuggestJoinGroupMsg extends System50Msg {

    /**
     * 系统消息内容
     */
    private String content = "该推荐处方符合【%s】的活动条件，是否将该患者加入该临观组？";

    /**
     * 是否操作入组标记
     * 0-否，1-是
     */
    private Integer operateFlag = 0;

    /**
     * 临观组模板id
     */
    private Long activityTemplateId;

}
