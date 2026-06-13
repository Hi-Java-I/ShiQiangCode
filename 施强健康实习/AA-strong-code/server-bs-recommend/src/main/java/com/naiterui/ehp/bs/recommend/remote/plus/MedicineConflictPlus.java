package com.naiterui.ehp.bs.recommend.remote.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.product.model.dto.medicine.MedicineConflictDTO;
import com.drstrong.health.product.model.request.medicine.QueryMedicineConflictRequest;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.MedicineConflictRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 药品冲突remote api plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:12 2025/9/16
 * @description ：药品冲突remote api plus
 */
@Component
@Slf4j
public class MedicineConflictPlus {

    @Resource
    private MedicineConflictRemoteApi medicineConflictRemoteApi;

    public List<MedicineConflictDTO> getMedicineConflictList(QueryMedicineConflictRequest request) {
        try {
            ResultVO<List<MedicineConflictDTO>> medicineConflictList = medicineConflictRemoteApi.getMedicineConflictList(request);
            if (!medicineConflictList.isSuccess()) {
                log.error("调用药品冲突接口异常,param:{}, result:{}", request, medicineConflictList);
                throw new BusinessException("调用药品冲突接口异常");
            }
            log.info("调用药品冲突接口成功,param:{}, result:{}", request, medicineConflictList);
            return medicineConflictList.getData();
        }catch (Exception e) {
            log.error("调用药品冲突接口异常,param:{}, error:{}", request, e);
            throw new BusinessException("调用药品冲突接口异常");
        }
    }
}
