package com.drstrong.health.user.vo.activity;

import com.drstrong.health.user.vo.contract.UserDiagnosisActionProcessEventContent;
import com.drstrong.health.user.vo.contract.UserItemActionProcessEventContent;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ActivityProjectPatientGroupDetailVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 9:24
 */
@Data
public class ActivityProjectPatientGroupDetailVO implements Serializable {
    private static final long serialVersionUID = 202503150924523523L;

    //入参
    private List<UserItemActionProcessEventContent> itemList;
    private List<UserDiagnosisActionProcessEventContent> diagnosisList;

    //符合的数据
    private List<UserItemActionProcessEventContent> matchedItemList;
    private List<UserDiagnosisActionProcessEventContent> matchedDiagnosisList;

    //不符合的数据
    private List<UserItemActionProcessEventContent> unmatchedItemList;
    private List<UserDiagnosisActionProcessEventContent> unmatchedDiagnosisList;
}
