package com.hengthay.ecommercebackendspring.profiles;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    @Mapping(target = "active", source = "active")
    @Mapping(target = "user", source = "user")
    ProfileDto toDto(Profile profile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "active", ignore = true)
    Profile toEntity(CreateProfileRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "active", ignore = true)
    void update(UpdateProfileRequest request, @MappingTarget Profile profile);
}
