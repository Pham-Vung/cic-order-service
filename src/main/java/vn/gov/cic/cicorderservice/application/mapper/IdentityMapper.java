package vn.gov.cic.cicorderservice.application.mapper;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IdentityMapper<T> implements BaseMapper<T, T> {
    @Override
    public T toEntity(T dto) {
        return dto;
    }

    @Override
    public T toDto(T entity) {
        return entity;
    }

    @Override
    public List<T> toListEntity(List<T> dtoList) {
        return dtoList;
    }

    @Override
    public List<T> toListDto(List<T> entities) {
        return entities;
    }
}


