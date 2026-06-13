package cn.strong.letao.work.order.model.request.distribute;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工单分配
 */

@Data
public class WorkOrderAllocateDto implements Serializable {

    /**
     * 测试白名单医生列表
     */
    List<Long> testDoctorIdList;
    /**
     * 医生黑名单列表
     */
    List<Long> blackDoctorIdList;

    /**
     * 医生助手--已有群组列表
     */
    Map<Long, Set<String>> assistantGroupIdMap;
    /**
     * 测试医助助手--已有群组列表
     */
    Map<Long, Set<String>> testAssistantGroupIdMap;

    /**
     * 医助--已有工单数
     */
    Map<Long, Integer> assistantWorkOrderNumMap;
    /**
     * 测试医助--已有工单数
     */
    Map<Long, Integer> testAssistantWorkOrderNumMap;

    /**
     * 医助列表--坐班中
     */
    List<Long> assistantIdList;
    /**
     * 测试医助列表--坐班中
     */
    List<Long> testAssistantIdList;

    /**
     * 医助map<erpId,userId>
     */
    Map<String,Long> erpUserIdMap;

    /**
     * 可用医助姓名--对应类型<erpId,姓名>
     */
    Map<String, String> assistantNameMap;


}
