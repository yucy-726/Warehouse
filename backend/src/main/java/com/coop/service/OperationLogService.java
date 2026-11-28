package com.coop.service;

import com.coop.pojo.OperationLog;
import java.util.List;

public interface OperationLogService {
    List<OperationLog> findAll();
    void log(Integer memberId, String memberName, String module, String action, Integer targetId, String targetDesc, String detail, String ip);
}
