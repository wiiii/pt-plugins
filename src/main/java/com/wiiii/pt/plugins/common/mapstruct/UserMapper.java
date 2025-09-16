package com.wiiii.pt.plugins.common.mapstruct;

import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.vo.UsersVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = org.mapstruct.factory.Mappers.getMapper(UserMapper.class);

    @Mapping(source = "userId", target = "id")
    @Mapping(source = "userName", target = "username")
    @Mapping(source = "seedBonus", target = "seedbonus")
    Users toEntity(UsersVo dto);

    @Mapping(source = "id", target = "userId")
    @Mapping(source = "username", target = "userName")
    @Mapping(source = "seedbonus", target = "seedBonus")
    UsersVo toVo(Users entity);

}
