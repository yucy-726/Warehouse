package com.coop.service.impl;

import com.coop.mapper.OperationLogMapper;
import com.coop.pojo.OperationLog;
import com.coop.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public List<OperationLog> findAll() {
        return operationLogMapper.findAll();
    }

    @Override
    public void log(Integer memberId, String memberName, String module, String action, Integer targetId, String targetDesc, String detail, String ip) {
        OperationLog log = new OperationLog();
        log.setMemberId(memberId);
        log.setMemberName(memberName);
        log.setModule(module);
        log.setAction(action);
        log.setTargetId(targetId);
        log.setTargetDesc(targetDesc);
        log.setDetail(detail);
        log.setIp(ip);
        operationLogMapper.insert(log);
    }
}
