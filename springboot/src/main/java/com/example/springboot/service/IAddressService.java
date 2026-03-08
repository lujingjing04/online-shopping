package com.example.springboot.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Address;

public interface IAddressService extends IService<Address> {

    /**
     * 根据用户ID查询所有地址
     */
    List<Address> selectByUserId(Integer userId);

    /**
     * 设置默认地址
     */
    void setDefault(Integer id, Integer userId);

    /**
     * 新增地址
     */
    void saveAddress(Address address);

    /**
     * 更新地址
     */
    void updateAddress(Address address);
}
