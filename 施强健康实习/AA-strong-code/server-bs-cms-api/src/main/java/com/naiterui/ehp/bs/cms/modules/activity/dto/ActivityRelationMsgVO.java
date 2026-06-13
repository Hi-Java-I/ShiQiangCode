package com.naiterui.ehp.bs.cms.modules.activity.dto;

import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationVO;
import lombok.Data;

import java.util.List;

@Data
public class ActivityRelationMsgVO {
    /**
     * 便捷结果
     */
    private boolean result = true;
    /**
     * 无效的关联(失效、作废的推荐方,下架的活动套餐)
     */
    private List<ActivityReleationVO> invalidList;

    /**
     * 其他进行中的关联
     */
    private List<ActivityReleationVO> otherUnderwayList;

    /**
     * 冲突的关联
     */
    private List<ActivityReleationVO> conflictList;
}
