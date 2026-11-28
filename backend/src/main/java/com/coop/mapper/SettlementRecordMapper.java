package com.coop.mapper;

import com.coop.pojo.SettlementRecord;
import java.util.List;

public interface SettlementRecordMapper {
    SettlementRecord findById(Integer id);
    List<SettlementRecord> findAll();
    void insert(SettlementRecord record);
    void update(SettlementRecord record);
    void delete(Integer id);
}
