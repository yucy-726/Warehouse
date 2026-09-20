package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Product;
import com.coop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 农产品管理
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/findById/{id}")
    public Result<Product> findById(@PathVariable Integer id) {
        return Result.success(productService.findById(id));
    }

    @GetMapping("/findAll")
    public Result<List<Product>> findAll() {
        return Result.success(productService.findAll());
    }

    @PostMapping("/insert")
    public Result<Void> insert(@Valid @RequestBody Product product) {
        productService.insert(product);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody Product product) {
        productService.update(product);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        productService.delete(id);
        return Result.success();
    }
}
