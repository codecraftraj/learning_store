package com.selflearning.store.mapping;

import com.selflearning.store.dtos.ProductDto;
import com.selflearning.store.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    ProductDto toDto(Product product);
    Product toEntity(ProductDto productDto);
    @Mapping(target = "id", ignore = true)
    Product update(ProductDto productDto, @MappingTarget Product product);
}
