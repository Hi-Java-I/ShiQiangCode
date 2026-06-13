//package cn.strong.letao.work.order.model.request.distribute;
//
//import lombok.Data;
//
//import java.io.Serializable;
//import java.util.List;
//import java.util.Map;
//
///**
// * 施强健康--工单分配的参数
// * 查询施强健康接口
// */
//@Data
//public class HealthWorkOrderAllocateDto implements Serializable {
//    private static final long serialVersionUID = 1L;
//
//    //测试白名单医生列表
//    List<Long> testDoctorIdList;
//    //医生黑名单列表
//    List<Long> blackDoctorIdList;
//    //可用医助列表--对应类型<erpId,类型>
//    Map<String, Integer> usableTypeMap;
//    //坐班中医助--对应类型<erpId,类型>
//    Map<String, Integer> onDutyTypeMap;
//    //可用医助姓名--对应类型<erpId,姓名>
//    Map<String, String> assistantNameMap;
//}
