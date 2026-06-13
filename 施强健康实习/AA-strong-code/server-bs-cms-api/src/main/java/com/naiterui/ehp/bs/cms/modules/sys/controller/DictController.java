package com.naiterui.ehp.bs.cms.modules.sys.controller;

import com.drstrong.health.product.remote.model.DictResponse;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dict;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 数据字典
 */
@Validated
@Api(tags = "数据字典")
@RestController
@RequestMapping("sys/dict")
public class DictController {

    @Autowired
    private IDictService dictService;

    /**
     * 字典列表
     */
    @SysLog("字典列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'sys:dict:list')")
    public ResponseEntity<List<Dict>> list() {
        List<Dict> dictTree = this.dictService.queryList();
        return ResponseEntity.ok(dictTree);
    }

    @GetMapping("/vue/list/{type}")
    public ResponseEntity<List<DictVO>> vueList(@PathVariable("type") String type) {
        List<DictVO> list = this.dictService.queryVueList(type);
        if (Objects.equals(type,"agency_hospital")){
            list.forEach(i->{
                if (Objects.nonNull(i.getCode())){
                    i.setValue(AgencyNewContant.getNameByCode(Integer.valueOf(i.getCode()),null));
                }
            });
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/vue/query/{type}")
    public DictResponse<List<DictVO>> vueQuery(@PathVariable("type") String type) {
        List<DictVO> list = this.dictService.queryVueList(type);
        return DictResponse.ok(list);
    }

    /**
     * 信息
     */
    @SysLog("字典信息")
    @GetMapping("/info/{id}")
    @PreAuthorize("hasPermission(authenticated,'sys:dict:info')")
    public ResponseEntity<Dict> info(@PathVariable("id") Long id) {
        Dict dict = this.dictService.getById(id);
        return ResponseEntity.ok(dict);
    }

    /**
     * 保存
     */
    @SysLog("保存字典")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'sys:dict:save')")
    public ResponseEntity save(@Valid @RequestBody Dict dict) {
        this.dictService.save(dict);
        return ResponseEntity.ok();
    }

    /**
     * 修改
     */
    @SysLog("修改字典")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'sys:dict:update')")
    public ResponseEntity update(@Valid @RequestBody Dict dict) {
        this.dictService.updateById(dict);
        return ResponseEntity.ok();
    }

    /**
     * 删除
     */
    @SysLog("删除字典")
    @PostMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'sys:dict:delete')")
    public ResponseEntity delete(@RequestBody Long[] ids) {
        this.dictService.removeByIds(Arrays.asList(ids));
        return ResponseEntity.ok();
    }

    @ApiOperation("附件上传图片")
    @PostMapping("/upload")
    @PreAuthorize("hasPermission(authenticated,'sys:dict:update')")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException {
        String url = this.dictService.upload(file);
        return ResponseEntity.ok(url);
    }

}
