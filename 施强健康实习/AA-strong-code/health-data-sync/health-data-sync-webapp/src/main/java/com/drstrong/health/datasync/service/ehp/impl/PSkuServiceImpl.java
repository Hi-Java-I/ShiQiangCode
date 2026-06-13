package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.PSkuMapper;
import com.drstrong.health.datasync.model.ehp.entity.PClassification;
import com.drstrong.health.datasync.model.ehp.entity.PMedicine;
import com.drstrong.health.datasync.model.ehp.entity.PProduct;
import com.drstrong.health.datasync.model.ehp.entity.PSku;
import com.drstrong.health.datasync.service.ehp.PClassificationService;
import com.drstrong.health.datasync.service.ehp.PMedicineService;
import com.drstrong.health.datasync.service.ehp.PProductService;
import com.drstrong.health.datasync.service.ehp.PSkuService;
import com.drstrong.health.datasync.service.his.remote.HisRemoteApiPlusService;
import com.drstrong.health.third.party.model.his.request.DrugSyncRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 单品表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Service
@Slf4j
public class PSkuServiceImpl extends ServiceImpl<PSkuMapper, PSku> implements PSkuService {

	@Resource
	PProductService productService;

	@Resource
	PMedicineService medicineService;

	@Resource
	PClassificationService classificationService;

	@Resource
	HisRemoteApiPlusService hisRemoteApiPlusService;

	/**
	 * 数据同步到 HIS
	 *
	 * @param pSku sku 信息
	 * @author liuqiuyi
	 * @date 2023/2/8 15:43
	 */
	@Override
	public void dataSyncToHis(PSku pSku) {
		if (Objects.isNull(pSku)) {
			return;
		}
		// 1.查询 spu 信息
		PProduct product = productService.getById(pSku.getProductId());
		if (Objects.isNull(product)) {
			log.error("根据productId未找到商品信息,不进行数据同步,productId:{}", pSku.getProductId());
			return;
		}
		// 2.查询药品剂型
		LambdaQueryWrapper<PMedicine> queryWrapper = new LambdaQueryWrapper<PMedicine>()
				.eq(PMedicine::getProductId, product.getId())
				.select(PMedicine::getAgentClassificationId);
		List<PMedicine> medicineList = medicineService.getBaseMapper().selectList(queryWrapper);
		if (CollectionUtil.isEmpty(medicineList)) {
			log.error("根据productId未找到p_medicine药品信息,不进行数据同步,productId:{}", pSku.getProductId());
			return;
		}
		Long agentClassificationId = medicineList.get(0).getAgentClassificationId();
		PClassification classification = classificationService.getById(agentClassificationId);
		if (Objects.isNull(classification)) {
			log.error("根据分类id未找到剂型信息,不进行数据同步,id:{}", agentClassificationId);
			return;
		}
		// 3.组装数据
		DrugSyncRequest drugSyncDTO = DrugSyncRequest.builder()
				.med_list_codg(pSku.getNumber())
				.drug_prodname(pSku.getName())
				.genname_codg(product.getCommonName())
				.drug_dosform_name(classification.getName())
				.drug_spec(pSku.getSpecification())
				.prodentp_name(product.getProductionEnterprise())
				.min_unt(pSku.getPackingUnitLimit())
				.min_unt_capacity(String.valueOf(pSku.getPackingUnitNumber()))
				.min_pacunt(pSku.getPackingUnitLimit())
				.pacunt(pSku.getPackingUnit())
				.convrat(pSku.getPackingUnitNumber())
				.drug_type("100")
				.build();

		// 4.调用 HIS 接口
		hisRemoteApiPlusService.drugSync(drugSyncDTO);
	}
}
