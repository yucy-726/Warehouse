package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.ProductCategory;
import com.coop.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 产品分类管理
 */
@RestController
@RequestMapping("/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService categoryService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<ProductCategory> findById(@PathVariable Integer id) {
        return Result.success(categoryService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<ProductCategory>> findAll() {
        return Result.success(categoryService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> insert(@Valid @RequestBody ProductCategory category) {
        categoryService.insert(category);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> update(@Valid @RequestBody ProductCategory category) {
        categoryService.update(category);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        categoryService.delete(id);
        return Result.success();
    }
}
