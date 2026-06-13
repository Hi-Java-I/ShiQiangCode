//package com.drstrong.health.eventcenter.services.impl;
//
//import com.drstrong.health.eventcenter.model.Event;
//import com.drstrong.health.eventcenter.services.EventHandler;
//import com.drstrong.health.eventcenter.workflow.engine.WorkFlowEngine;
//import org.springframework.stereotype.Component;
//
//@Component
//public class WorkFlowEventHandler implements EventHandler {
//
//    private WorkFlowEngine engine = null;
//
//    @Override
//    public Object handle(Event event) {
//        String flowName = event.getType()+"_flow";
//        engine.run(flowName);
//        return null;
//    }
//}
