package com.naiterui.ehp.bs.cms.common.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * Controller公共组件
 */
public abstract class AbstractController {

    @Autowired
    protected HttpServletRequest request;

    //@InitBinder
    //protected void initBinder(WebDataBinder binder) {
    //
    //}
}