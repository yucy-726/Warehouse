package com.coop.mapper;

import com.coop.pojo.OperationLog;
import java.util.List;

public interface OperationLogMapper {
    List<OperationLog> findAll();
    void insert(OperationLog log);
}
