package com.naiterui.ehp.bs.recommend.remote.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.product.model.dto.medicine.MedicineReasonableWhiteListDTO;
import com.drstrong.health.product.model.request.medicine.QueryMedicineReasonableWhiteListRequest;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.MedicineReasonableWhiteListRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 药品合理用药白名单remote api plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:07 2025/9/16
 * @description ：药品合理用药白名单remote api plus
 */
@Component
@Slf4j
public class MedicineReasonableWhiteListPlus {

    @Resource
    private MedicineReasonableWhiteListRemoteApi medicineReasonableWhiteListRemoteApi;

    public List<MedicineReasonableWhiteListDTO> getMedicineReasonableWhiteList(QueryMedicineReasonableWhiteListRequest request) {
        try {
            ResultVO<List<MedicineReasonableWhiteListDTO>> result = medicineReasonableWhiteListRemoteApi.getMedicineReasonableWhiteList(request);
            if (!result.isSuccess()) {
                log.error("调用药品合理用药白名单接口异常,param:{}, result:{}", request, result);
                throw new BusinessException("调用药品合理用药白名单接口异常");
            }
            log.info("调用药品合理用药白名单接口成功,param:{}, result:{}", request, result);
            return result.getData();
        }catch (Exception e) {
            log.error("调用药品合理用药白名单接口异常,param:{}, error:{}", request, e);
            throw new BusinessException("调用药品合理用药白名单接口异常");
        }
    }
}
