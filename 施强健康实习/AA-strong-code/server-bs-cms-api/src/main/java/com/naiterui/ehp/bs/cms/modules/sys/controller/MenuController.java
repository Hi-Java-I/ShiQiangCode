package com.naiterui.ehp.bs.cms.modules.sys.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Menu;
import com.naiterui.ehp.bs.cms.modules.sys.service.IMenuService;

import io.swagger.annotations.Api;

/**
 * 系统菜单
 */
@Validated
@Api(tags = "菜单管理")
@RestController
@RequestMapping("/sys/menu")
public class MenuController extends AbstractController {

    @Autowired
    private IMenuService menuService;

    /**
     * 导航菜单
     */
    @SysLog("导航菜单")
    @GetMapping("/nav")
    public ResponseEntity<List<Menu>> nav() {
        Long id = UserUtils.getUser().getId();
        List<Menu> menuList = this.menuService.getUserMenuList(id);
        return ResponseEntity.ok(menuList);
    }

    /**
     * 所有菜单列表
     */
    @SysLog("所有菜单列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'sys:menu:list')")
    public ResponseEntity<List<Menu>> list() {
        List<Menu> menuList = this.menuService.queryList();
        return ResponseEntity.ok(menuList);
    }

    /**
     * 查询没有隐藏的菜单
     */
    @SysLog("查询没有隐藏的菜单")
    @GetMapping("/list/nothidden")
    @PreAuthorize("hasPermission(authenticated,'sys:menu:list')")
    public ResponseEntity<List<Menu>> listNotHidden() {
        List<Menu> menuList = this.menuService.queryNotHiddenList();
        return ResponseEntity.ok(menuList);
    }

    /**
     * 选择菜单(添加、修改菜单)
     */
    @SysLog("选择菜单(添加、修改菜单)")
    @GetMapping("/select")
    public ResponseEntity<List<Menu>> select() {
        // 查询列表数据
        List<Menu> menuList = this.menuService.queryNotButtonList();
        return ResponseEntity.ok(menuList);
    }

    /**
     * 菜单信息
     */
    @SysLog("获取菜单信息")
    @GetMapping("/info/{menuId}")
    @PreAuthorize("hasPermission(authenticated,'sys:menu:info')")
    public ResponseEntity<Menu> info(@PathVariable("menuId") Long menuId) {
        Menu menu = this.menuService.getById(menuId);
        return ResponseEntity.ok(menu);
    }

    /**
     * 保存
     */
    @SysLog("保存菜单")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'sys:menu:save')")
    public ResponseEntity save(@RequestBody Menu menu) {
        this.menuService.save(menu);
        return ResponseEntity.ok();
    }

    /**
     * 修改
     */
    @SysLog("修改菜单")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'sys:menu:update')")
    public ResponseEntity update(@RequestBody Menu menu) {
        this.menuService.updateById(menu);
        return ResponseEntity.ok();
    }

    /**
     * 删除
     */
    @SysLog("删除菜单")
    @GetMapping("/delete/{menuId}")
    @PreAuthorize("hasPermission(authenticated,'sys:menu:delete')")
    public ResponseEntity delete(@PathVariable("menuId") long menuId) throws BusinessException {
        this.menuService.delete(menuId);
        return ResponseEntity.ok();
    }

}
