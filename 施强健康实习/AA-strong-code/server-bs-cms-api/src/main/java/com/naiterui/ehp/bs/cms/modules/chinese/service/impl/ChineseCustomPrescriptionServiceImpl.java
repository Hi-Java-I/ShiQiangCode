package com.naiterui.ehp.bs.cms.modules.chinese.service.impl;

import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bs.cms.modules.chinese.feign.ICustomPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.service.ChineseCustomPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CMSChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;
import com.naiterui.ehp.bs.cms.modules.mall.service.impl.MallProductServicePlus;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChineseCustomPrescriptionServiceImpl implements ChineseCustomPrescriptionService {

    @Autowired
    private ICustomPrescriptionFeignClient customPrescriptionFeignClient;

    @Autowired
    private MallProductServicePlus mallProductServicePlus;

    @Override
    public PageVO<CMSChineseCustomPrescriptionVO> queryPage(CommonPrescriptonQueryVO commonPrescriptonQueryVO) {
        PageVO<ChineseCustomPrescriptionVO> pageVO = customPrescriptionFeignClient.pageList(commonPrescriptonQueryVO).get(0);
        List<ChineseCustomPrescriptionVO> result = pageVO.getResult();
        List<CMSChineseCustomPrescriptionVO> cmsResult = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(result)) {
            for (ChineseCustomPrescriptionVO vo : result) {
                CMSChineseCustomPrescriptionVO cms = new CMSChineseCustomPrescriptionVO();
                BeanUtils.copyProperties(vo, cms);
                List<MedicineDetailBO> medicineDetails = vo.getMedicineDetails();

                //中药房 调用商城获取最新信息
                mallProductServicePlus.convertCustomChineseMedicineDetail(medicineDetails, vo.getDoctorId());
                if (CollectionUtils.isNotEmpty(medicineDetails)) {
                    cms.setTotalPrice(medicineDetails.stream().map(MedicineDetailBO :: getPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
                }
                if(cms.getPrescriptonId()==0){
                    cms.setSourceString("新建");
                }else {
                    cms.setSourceString("推荐处方("+vo.getPrescriptonId()+")");
                }
                cmsResult.add(cms);
//                cms.setMedicineDetails(sb.substring(0, sb.length() - 1));
//                sb = new StringBuilder();
//                sb.append("用药方式：" + vo.getUsage().getMode() + "，");
//                sb.append("帖数：" + vo.getUsage().getPostsNum() + "帖，");
//                sb.append("服用方式：" + vo.getUsage().getTakeMode() + "，");
//                sb.append("服用时间：" + vo.getUsage().getTakeTime() + "，");
//                cms.setUsage(sb.substring(0, sb.length() - 1));
//                cmsResult.add(cms);
            }
        }
        return PageVO.newBuilder()
                .pageNo(pageVO.getPageNo())
                .pageSize(pageVO.getPageSize())
                .totalCount(pageVO.getTotalCount())
                .result(cmsResult).build();
    }
}
