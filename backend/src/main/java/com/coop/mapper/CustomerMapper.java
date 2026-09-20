package com.coop.mapper;

import com.coop.pojo.Customer;

import java.util.List;

public interface CustomerMapper {
    Customer findById(Integer id);
    List<Customer> findAll();
    void insert(Customer customer);
    void update(Customer customer);
    void delete(Integer id);
}
