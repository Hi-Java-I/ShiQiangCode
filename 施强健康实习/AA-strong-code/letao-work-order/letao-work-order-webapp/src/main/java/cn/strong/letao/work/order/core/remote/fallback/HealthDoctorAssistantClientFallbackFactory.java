package cn.strong.letao.work.order.core.remote.fallback;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.model.dto.BatchDealSubTaskRequest;
import cn.strong.letao.work.order.model.dto.ToBePayDealDto;
import cn.strong.letao.work.order.model.request.health.AllocateOneWorkOrderRequest;
import cn.strong.letao.work.order.model.request.health.EvaluationPushRequest;
import cn.strong.letao.work.order.model.request.health.HaveWorkRecordRequest;
import cn.strong.letao.work.order.model.request.health.WorkOrderFromBdToDaRequest;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 */
@Component
public class HealthDoctorAssistantClientFallbackFactory implements FallbackFactory<HealthDoctorAssistantClient> {
    @Override
    public HealthDoctorAssistantClient create(Throwable throwable) {
        return new HealthDoctorAssistantClient() {

            @Override
            public JSONObject sendAllocateWorkOrder(List<String> request) {
                return null;
            }

            @Override
            public JSONObject queryAllocateInfo() {
                return null;
            }

            @Override
            public JSONObject doctorBlackList() {
                return null;
            }

            @Override
            public List<ToBePayDealDto> getToBePayDealDtos(List<ToBePayDealDto> toBePayDealDtos) {
                return null;
            }

            @Override
            public JSONObject haveWorkRecord(HaveWorkRecordRequest request) {
                return null;
            }

            @Override
            public JSONObject evaluationPush(EvaluationPushRequest request) {
                return null;
            }

            @Override
            public JSONObject allocateOneWorkOrder(AllocateOneWorkOrderRequest request) {
                return null;
            }

            @Override
            public JSONObject bdToDaWorkOrder(List<WorkOrderFromBdToDaRequest> requestList) {
                return null;
            }

            @Override
            public String getIfFinishBdSubTask(List<Long> workOrderIds) {
                return null;
            }

            @Override
            public void create(WorkOrderBusinessType businessType, String workOrderId) {

            }

            @Override
            public String judgeIfGenerateDaWorkOrder(List<Long> ucDoctorIds) {
                return null;
            }

            @Override
            public Result<Void> dealSubTaskStatusByOrderId(BatchDealSubTaskRequest request) {
                return null;
            }
        };
    }
}
