package com.coop.service;

import com.coop.pojo.Customer;

import java.util.List;

public interface CustomerService {
    Customer findById(Integer id);
    List<Customer> findAll();
    void insert(Customer customer);
    void update(Customer customer);
    void delete(Integer id);
}
