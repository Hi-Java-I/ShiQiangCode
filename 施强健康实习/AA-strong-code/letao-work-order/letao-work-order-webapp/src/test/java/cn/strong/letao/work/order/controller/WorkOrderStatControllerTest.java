package cn.strong.letao.work.order.controller;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.constants.BdManagerDeptWorkOrderStatTimeSection;
import cn.strong.model.auth.BaseUserInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;


/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/21 17:22.
 */
class WorkOrderStatControllerTest extends SpringBootTests {

    @Resource
    private WorkOrderStatController controller;

    @Test
    @DisplayName("BD管理查询部门工单统计")
    void statBdManagerWorkOrder() {
        Integer type = BdManagerDeptWorkOrderStatTimeSection.THIS_WEEK.getCode();
        BaseUserInfo userInfo = new BaseUserInfo();
        System.out.println("------------------------>");
        System.out.println(controller.statBdManagerWorkOrder(type, userInfo));
        System.out.println("<------------------------");
    }

    @Test
    @DisplayName("BD查询工单统计")
    void statBdWorkOrder() {
        Integer type = BdManagerDeptWorkOrderStatTimeSection.THIS_WEEK.getCode();
        BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(714279L);
        System.out.println("------------------------>");
        System.out.println(controller.statBdWorkOrder(type, userInfo));
        System.out.println("<------------------------");
    }
}
