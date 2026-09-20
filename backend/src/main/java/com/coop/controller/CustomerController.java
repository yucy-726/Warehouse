package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Customer;
import com.coop.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户管理
 */
@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/findById/{id}")
    public Result<Customer> findById(@PathVariable Integer id) {
        return Result.success(customerService.findById(id));
    }

    @GetMapping("/findAll")
    public Result<List<Customer>> findAll() {
        return Result.success(customerService.findAll());
    }

    @PostMapping("/insert")
    public Result<Void> insert(@Valid @RequestBody Customer customer) {
        customerService.insert(customer);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody Customer customer) {
        customerService.update(customer);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        customerService.delete(id);
        return Result.success();
    }
}
