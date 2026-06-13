package cn.strong.letao.work.order.facade.oaworkflow.api;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.form.CreateFormParam;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.form.FormSettingDTO;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.form.GetSettingByFormCodeParam;
import feign.Headers;
import feign.Param;
import feign.QueryMap;
import feign.RequestLine;

import java.util.Map;

/**
 * OA 表单 api
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:34
 */
@Headers("content-type: application/json; charset=utf-8")
public interface OaFormApi {

    String PREFIX = "/oaapi";

    /**
     * 根据 formCode 获取表单定义
     */
    @RequestLine("GET " + PREFIX + "/userapply/getFormTemplateById.htm")
    Result<FormSettingDTO> getSettingByFormCode(@QueryMap GetSettingByFormCodeParam param);

    /**
     * 创建
     *
     * @return 表单 id
     */
    @RequestLine("POST " + PREFIX + "/userapply/addUserForm.htm")
    Result<Long> create(CreateFormParam param);

    /**
     * 查询流程状态
     *
     * @return 表单 id
     */
    @RequestLine("GET " + PREFIX + "/remote/forms/workflow/status.htm?ids={ids}")
    Result<Map<Long, Long>> queryWorkflowStatus(@Param("ids") String formIds);
}