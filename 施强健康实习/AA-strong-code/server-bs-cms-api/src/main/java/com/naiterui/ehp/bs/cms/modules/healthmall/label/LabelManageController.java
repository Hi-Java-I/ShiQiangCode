package com.naiterui.ehp.bs.cms.modules.healthmall.label;

import com.drstrong.health.product.model.dto.label.LabelExtendDTO;
import com.drstrong.health.product.model.request.label.SaveLabelRequest;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.label.LabelManageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/6/7 15:37
 */
@RestController
@RequestMapping("/auth/store/label")
@Slf4j
@Api(tags = {"标签管理"}, description = "标签管理")
public class LabelManageController {
	@Resource
	LabelManageRemoteApi labelManageRemoteApi;

	@ApiOperation("标签列表查询")
	@GetMapping({"/query/all"})
	@PreAuthorize("hasPermission(authenticated,'store:label:query:all')")
	ResultVO<List<LabelExtendDTO>> queryAll(@RequestParam(value = "storeId", required = false) Long storeId, @RequestParam(value = "backstageCategoryId", required = false) Long backstageCategoryId) {
		return labelManageRemoteApi.queryAll(storeId, backstageCategoryId);
	}

	@ApiOperation("标签保存或者更新")
	@PostMapping({"/label/save-or-update"})
	@PreAuthorize("hasPermission(authenticated,'store:label:saveOrUpdate')")
	ResultVO<Void> saveOrUpdate(@RequestBody @Valid SaveLabelRequest saveLabelRequest) {
		JwtUser user = UserUtils.getUser();
		saveLabelRequest.setOperatorId(user.getId());
		saveLabelRequest.setOperatorName(user.getUsername());
		return labelManageRemoteApi.saveOrUpdate(saveLabelRequest);
	}
}
