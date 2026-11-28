package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.PurchaseOrderMapper;
import com.coop.mapper.SupplierMapper;
import com.coop.pojo.Supplier;
import com.coop.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierServiceImpl implements SupplierService {

    @Autowired
    private SupplierMapper supplierMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Override
    public Supplier findById(Integer id) {
        Supplier supplier = supplierMapper.findById(id);
        if (supplier == null) throw new BizException("供应商不存在");
        return supplier;
    }

    @Override
    public List<Supplier> findAll() {
        return supplierMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(Supplier supplier) {
        supplierMapper.insert(supplier);
    }

    @Override
    @Transactional
    public void update(Supplier supplier) {
        if (supplier.getId() == null) throw new BizException("供应商ID不能为空");
        findById(supplier.getId());
        supplierMapper.update(supplier);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (id == null) throw new BizException("供应商ID不能为空");
        findById(id);
        if (purchaseOrderMapper.countBySupplier(id) > 0) {
            throw new BizException("该供应商已有采购记录，无法删除");
        }
        supplierMapper.delete(id);
    }
}
