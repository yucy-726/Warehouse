package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.CustomerMapper;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.pojo.Customer;
import com.coop.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private WarehouseOrderMapper warehouseOrderMapper;

    @Override
    public Customer findById(Integer id) {
        Customer customer = customerMapper.findById(id);
        if (customer == null) throw new BizException("客户不存在");
        return customer;
    }

    @Override
    public List<Customer> findAll() {
        return customerMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(Customer customer) {
        customerMapper.insert(customer);
    }

    @Override
    @Transactional
    public void update(Customer customer) {
        if (customer.getId() == null) throw new BizException("客户ID不能为空");
        findById(customer.getId());
        customerMapper.update(customer);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (id == null) throw new BizException("客户ID不能为空");
        findById(id);
        if (warehouseOrderMapper.countByCustomer(id) > 0) {
            throw new BizException("该客户已存在出入库单据，无法删除");
        }
        customerMapper.delete(id);
    }
}
