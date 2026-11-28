package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.SettlementRecordMapper;
import com.coop.pojo.SettlementRecord;
import com.coop.service.SettlementRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class SettlementRecordServiceImpl implements SettlementRecordService {

    @Autowired
    private SettlementRecordMapper settlementRecordMapper;

    @Override
    public SettlementRecord findById(Integer id) {
        SettlementRecord record = settlementRecordMapper.findById(id);
        if (record == null) throw new BizException("结算记录不存在");
        return record;
    }

    @Override
    public List<SettlementRecord> findAll() {
        return settlementRecordMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(SettlementRecord record) {
        record.setSettleNo(generateSettleNo());
        if (record.getStatus() == null) record.setStatus("PENDING");
        settlementRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public void update(SettlementRecord record) {
        if (record.getId() == null) throw new BizException("结算记录ID不能为空");
        findById(record.getId());
        settlementRecordMapper.update(record);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        findById(id);
        settlementRecordMapper.delete(id);
    }

    private String generateSettleNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = (int) (Math.random() * 9000) + 1000;
        return "JS" + ts + rand;
    }
}
