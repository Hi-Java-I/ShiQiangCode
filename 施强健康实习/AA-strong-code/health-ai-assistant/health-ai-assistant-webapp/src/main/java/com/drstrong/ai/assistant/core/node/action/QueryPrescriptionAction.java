package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.PatientLabelTool;
import com.drstrong.ai.assistant.core.tools.PrescriptionTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询处方node
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:53 2025/7/8
 * @description ：查询处方node
 */
@Component(value = NodeConstant.QUERY_PRESCRIPTION_NODE)
@Slf4j
public class QueryPrescriptionAction extends AbstractNodeAction {

    @Resource
    private PrescriptionTool prescriptionTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String,Object> paramMap = new HashMap<>();
        Chat chat = (Chat)overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        PrescriptionTool.PrescriptionRequest prescriptionRequest = new PrescriptionTool.PrescriptionRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String prescription = prescriptionTool.apply(prescriptionRequest);
        //判断是否存在未购处方
        JSONArray array = JSONUtil.parseArray(prescription);
        boolean b = array.stream()
                .map(obj -> (JSONObject) obj)
                .anyMatch(obj -> "未购买".equals(obj.get("支付状态")));
        paramMap.put(GraphParamConstant.SHOW_BUY_TAG, b);
        paramMap.put(GraphParamConstant.PRESCRIPTION_PARAM, prescription);
        return paramMap;
    }
}
