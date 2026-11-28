package com.coop.service;

import com.coop.pojo.SettlementRecord;
import java.util.List;

public interface SettlementRecordService {
    SettlementRecord findById(Integer id);
    List<SettlementRecord> findAll();
    void insert(SettlementRecord record);
    void update(SettlementRecord record);
    void delete(Integer id);
}
