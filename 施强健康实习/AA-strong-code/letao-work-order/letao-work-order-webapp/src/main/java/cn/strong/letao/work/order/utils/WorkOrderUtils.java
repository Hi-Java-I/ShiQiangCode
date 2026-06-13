package cn.strong.letao.work.order.utils;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.response.SelectWorkOrderListResponse;
import cn.strong.letao.work.order.model.response.SelectWorkOrderResponse;
import com.google.common.base.Strings;

import java.time.LocalDateTime;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/19 13:53.
 */
public class WorkOrderUtils {
    private WorkOrderUtils() {}

    public static final String NULL_JSON = "{}";

    public static WorkorderInfo createEmptyWorkOrder(Long parentId, Integer type, Integer source, Integer businessType) {
        WorkorderInfo info = new WorkorderInfo();
        info.setTitle("");
        info.setType(type);
        info.setPriority(WorkOrderPriority.NORMAL.getCode());
        info.setSource(source);
        info.setState(WorkOrderState.INIT.getCode());
        info.setParentId(parentId);
        info.setBusinessType(businessType);
        info.setRemark("");
        info.setBelongUserId(0L);
        info.setCompleteUserId(0L);
        info.setDuration(0L);
        info.setStartTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
        if(WorkOrderType.BD_REPLY.getCode().equals(type) || WorkOrderType.CUSTOM.getCode().equals(type)) {
            info.setStartTime(LocalDateTime.now());
        }
        info.setCompleteTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
        info.setTimeoutTime(LocalDateTime.of(2099, 12, 31, 23, 59, 59));
        info.setExtraInfo(NULL_JSON);
        info.setSubState(NULL_JSON);
        info.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        return info;
    }

    public static String renamePatientName(String name) {
        String rename;
        if (Strings.isNullOrEmpty(name)) {
            rename = "xx";
        } else {
            rename = name.substring(0, 1);
            rename += name.length() <= 2 ? "X" : "XX";
        }
        return rename;
    }


    public static <T extends SelectWorkOrderListResponse> T convert(WorkorderInfo info, T response) {
        response.setNo(info.getId() + "");
        response.setId(info.getId() + "");
        response.setType(info.getType());
        response.setPriority(info.getPriority());
        response.setState(info.getState());
        response.setTitle(info.getTitle());
        response.setCreateTime(info.getCreatedOn());
        response.setTimeoutTime(info.getTimeoutTime());
        response.setProcessTitle(info.getProcessTitle());
        response.setBusinessType(info.getBusinessType());
        response.setSubState(info.getSubState());
        response.setExtraInfo(info.getExtraInfo());
        response.setBelongUserId(info.getBelongUserId());
        response.setSourceUserId(info.getCreatedBy());
        response.setHasExpired(info.getHasExpired());
        response.setStartTime(info.getStartTime());
        response.setRemark(info.getRemark());
        return response;
    }


    public static <T extends SelectWorkOrderResponse> T convertDetail(WorkorderInfo info, T response) {
        convert(info, response);
        response.setSource(info.getSource());
        response.setRemark(info.getRemark());
        if(BaseCode.getByCode(WorkOrderSource.class,info.getSource())!=null){
            response.setSourceName(BaseCode.getByCode(WorkOrderSource.class,info.getSource()).getName());
        }
        return response;
    }

}
