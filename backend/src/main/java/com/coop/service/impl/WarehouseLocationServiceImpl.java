package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.WarehouseLocationMapper;
import com.coop.pojo.WarehouseLocation;
import com.coop.service.WarehouseLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseLocationServiceImpl implements WarehouseLocationService {

    @Autowired
    private WarehouseLocationMapper locationMapper;

    @Override
    public WarehouseLocation findById(Integer id) {
        WarehouseLocation location = locationMapper.findById(id);
        if (location == null) throw new BizException("库位不存在");
        return location;
    }

    @Override
    public List<WarehouseLocation> findAll() {
        return locationMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(WarehouseLocation location) {
        locationMapper.insert(location);
    }

    @Override
    @Transactional
    public void update(WarehouseLocation location) {
        if (location.getId() == null) throw new BizException("库位ID不能为空");
        findById(location.getId());
        locationMapper.update(location);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        findById(id);
        locationMapper.delete(id);
    }
}
