package com.example.springboot.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Address;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.AddressMapper;
import com.example.springboot.mapper.exception.ServiceException;
import com.example.springboot.service.IAddressService;
import com.example.springboot.utils.TokenUtils;

import cn.hutool.core.date.DateUtil;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements IAddressService {

    @Override
    public List<Address> selectByUserId(Integer userId) {
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId);
        queryWrapper.orderByDesc(Address::getIsDefault);  // 默认地址排在前面
        queryWrapper.orderByDesc(Address::getTime);  // 然后按时间倒序
        return this.list(queryWrapper);
    }

    @Override
    public void setDefault(Integer id, Integer userId) {
        // 1. 先将该用户的所有地址设为非默认
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId);
        List<Address> addresses = this.list(queryWrapper);
        for (Address address : addresses) {
            address.setIsDefault(false);
            this.updateById(address);
        }
        
        // 2. 设置指定地址为默认
        Address address = this.getById(id);
        if (address == null) {
            throw new ServiceException("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw new ServiceException("无权操作此地址");
        }
        address.setIsDefault(true);
        this.updateById(address);
    }

    @Override
    public void saveAddress(Address address) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("请先登录");
        }
        
        address.setUserId(currentUser.getId());
        address.setTime(DateUtil.now());
        
        // 如果这是第一个地址，自动设为默认
        List<Address> existingAddresses = this.selectByUserId(currentUser.getId());
        if (existingAddresses.isEmpty()) {
            address.setIsDefault(true);
        } else if (address.getIsDefault() == null || !address.getIsDefault()) {
            address.setIsDefault(false);
        }
        
        // 如果设置为默认地址，需要先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault()) {
            for (Address addr : existingAddresses) {
                addr.setIsDefault(false);
                this.updateById(addr);
            }
        }
        
        this.save(address);
    }

    @Override
    public void updateAddress(Address address) {
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("请先登录");
        }
        
        Address dbAddress = this.getById(address.getId());
        if (dbAddress == null) {
            throw new ServiceException("地址不存在");
        }
        if (!dbAddress.getUserId().equals(currentUser.getId())) {
            throw new ServiceException("无权操作此地址");
        }
        
        // 如果设置为默认地址，需要先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() && !dbAddress.getIsDefault()) {
            this.setDefault(address.getId(), currentUser.getId());
        }
        
        this.updateById(address);
    }
}
