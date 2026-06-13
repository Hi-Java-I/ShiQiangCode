package com.naiterui.ehp.bs.recommend.controller.medication;

import com.alibaba.fastjson.JSON;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.CommonPrescriptionGroup;
import com.naiterui.ehp.bs.recommend.dao.IDrCommonPrescriptionDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IDrCommonPrescriptionService;
import com.naiterui.ehp.bs.recommend.vo.HotRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.HotRecomInfoVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.CmsCommonPrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author guoyongxiang
 * @date 2020/6/16 13:14
 * @since 1.0.0
 */
@Api(tags = "西药常用处方")
@Slf4j
@RequestMapping("hotRecom")
@RestController
public class HotRecomController {

    @Autowired
    private IDrCommonPrescriptionService drCommonPrescriptionService;


    @Autowired
    private IDrCommonPrescriptionDao drCommonPrescriptionDao;

    @RequestMapping("/initDiagnoses")
    @ApiOperation(value = "西药常用处方诊断初始化", notes = "西药常用处方诊断初始化", httpMethod = "GET")
    public ResponseVO<Boolean> initDiagnoses() {
        drCommonPrescriptionService.saveInitDiagnoses();
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, true);
    }

    /**
     * 常用处方列表
     *
     * @param doctorId
     *
     * @return
     */
    @RequestMapping("/list")
    @ApiOperation(value = "常用处方列表", notes = "常用处方列表", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "query") })
    public ResponseVO<PageVO<HotRecomInfoVO>> pageHotRecom(Long doctorId, PageParamVO pageParamVO) {
        PageVO<HotRecomInfoVO> pageVO = drCommonPrescriptionService.getDrCommonPrescriptionInfo(doctorId, pageParamVO.getPage(), pageParamVO.getNum(),
                pageParamVO.getOffset());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, pageVO);
    }


    /**
     * 2.21 常用处方列表
     *
     * @param doctorId
     *
     * @return
     */
    @GetMapping("/group/list")
    @ApiOperation(value = "常用处方列表", notes = "常用处方列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "query")})
    public ResponseVO<List<HotRecomInfoVO>> groupList(Long doctorId, PageParamVO pageParamVO, String keyword) {
        List<HotRecomInfoVO> list = drCommonPrescriptionService.groupList(doctorId, pageParamVO.getPage(), pageParamVO.getNum(),
                pageParamVO.getOffset(), keyword);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    /**
     * 添加或修改常用处方
     *
     * @param param
     *
     * @return
     */
    @PostMapping("/save")
    @ApiOperation(value = "添加或修改常用处方", notes = "添加或修改常用处方", httpMethod = "POST")
    public ResponseVO<Void> saveHotRecom(Long doctorId, @RequestBody HotRecomDetailVO param) throws BusinessException {
        log.info("添加或修改常用处方, doctorId {}, param {}", doctorId, param.toString());
        // 诊断名称,升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id
        drCommonPrescriptionService.checkDiagonsisIsLatestVersion(param.getDiagnosis());
        if (param.getId() != null) {
            this.drCommonPrescriptionService.update(param, doctorId);
        } else {
            this.drCommonPrescriptionService.save(param, doctorId);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 新增常用方分组
     * @param doctorId
     * @param groupName
     * @return
     */
    @PostMapping("/group/save")
    @ApiOperation(value = "新增常用方分组", notes = "添加或修改常用处方", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "groupName", value = "分组名称", dataType = "String", paramType = "form")})
    public ResponseVO<CommonPrescriptionGroup> saveGroup(@RequestParam(value = "doctorId")Long doctorId,@RequestParam(value = "groupName") String groupName) throws BusinessException {
        log.info("新增常用方分组, doctorId {}, groupName {}", doctorId, groupName);
        CommonPrescriptionGroup commonPrescriptionGroup = drCommonPrescriptionService.saveGroup(doctorId, groupName);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,commonPrescriptionGroup);
    }

    /**
     * 常用方名称列表
     * @param doctorId
     * @return
     */
    @GetMapping("/groupName/list")
    @ApiOperation(value = "常用方名称列表", notes = "常用方名称列表", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "groupName", value = "分组名称", dataType = "String", paramType = "query")})
    public ResponseVO<List<CommonPrescriptionGroup>> groupNameList(@RequestParam(value = "doctorId")Long doctorId) {
        log.info("常用方名称列表, doctorId {}", doctorId);
        List<CommonPrescriptionGroup> commonPrescriptionGroups = drCommonPrescriptionService.groupNameList(doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,commonPrescriptionGroups);
    }

    /**
     * 常用处方详情
     *
     * @param id
     *
     * @return
     */
    @RequestMapping("/detail")
    @ApiOperation(value = "常用处方详情", notes = "常用处方详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "常用处方ID", dataType = "long", paramType = "query") })
    public ResponseVO<HotRecomDetailVO> hotRecomDetail(Long id, Long doctorId) throws BusinessException {
        HotRecomDetailVO detailVO = this.drCommonPrescriptionService.detail(id, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, detailVO);
    }

    @RequestMapping("/remove")
    @ApiOperation(value = "删除常用处方", notes = "删除常用处方", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "常用处方ID", dataType = "long", paramType = "query") })
    public ResponseVO<Void> hotRecomRemove(Long id) throws BusinessException {
        this.drCommonPrescriptionService.delete(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "西医常用方分页列表")
    @GetMapping("/page/list")
    public ResponseVO<PageVO<CmsCommonPrescriptionVO>> pageList(@RequestBody CommonPrescriptonQueryVO commonPrescriptonQueryVO) throws BusinessException{
        log.info("西医常用方分页列表,{}", JSON.toJSONString(commonPrescriptonQueryVO));
        return PublicService.returnResponseVO(this.drCommonPrescriptionService.pageList(commonPrescriptonQueryVO));
    }
}
