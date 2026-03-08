package com.example.springboot.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.springboot.common.Result;
import com.example.springboot.entity.Address;
import com.example.springboot.service.IAddressService;
import com.example.springboot.utils.TokenUtils;

@CrossOrigin
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private IAddressService addressService;

    /**
     * 新增地址
     */
    @PostMapping("/add")
    public Result add(@RequestBody Address address) {
        addressService.saveAddress(address);
        return Result.success();
    }

    /**
     * 修改地址
     */
    @PutMapping("/update")
    public Result update(@RequestBody Address address) {
        addressService.updateAddress(address);
        return Result.success();
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        addressService.removeById(id);
        return Result.success();
    }

    /**
     * 查询当前用户的所有地址
     */
    @GetMapping("/selectAll")
    public Result selectAll() {
        com.example.springboot.entity.User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            return Result.error("请先登录");
        }
        List<Address> addresses = addressService.selectByUserId(currentUser.getId());
        return Result.success(addresses);
    }

    /**
     * 根据ID查询地址
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Address address = addressService.getById(id);
        return Result.success(address);
    }

    /**
     * 设置默认地址
     */
    @PostMapping("/setDefault/{id}")
    public Result setDefault(@PathVariable Integer id) {
        com.example.springboot.entity.User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            return Result.error("请先登录");
        }
        addressService.setDefault(id, currentUser.getId());
        return Result.success();
    }
}
