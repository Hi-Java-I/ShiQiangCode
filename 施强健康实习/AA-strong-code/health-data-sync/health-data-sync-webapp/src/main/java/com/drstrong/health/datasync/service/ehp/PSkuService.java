package com.drstrong.health.datasync.service.ehp;

import com.drstrong.health.datasync.model.ehp.entity.PSku;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 单品表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface PSkuService extends IService<PSku> {

	/**
	 * 数据同步到 HIS
	 *
	 * @param pSku sku 信息
	 * @author liuqiuyi
	 * @date 2023/2/8 15:43
	 */
	void dataSyncToHis(PSku pSku);
}
