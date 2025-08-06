package com.selflearning.store.mapping;

import com.selflearning.store.dtos.CartDto;
import com.selflearning.store.dtos.CartItemDto;
import com.selflearning.store.entities.Cart;
import com.selflearning.store.entities.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    // ===================== MAP CART ENTITY TO DTO =====================
    // Converts a Cart entity object to its corresponding CartDto object
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    CartDto toDto(Cart cart);

    // ===================== MAP CART ITEM ENTITY TO DTO =====================
    // Converts a CartItem entity to CartItemDto
    // Adds a custom mapping for the field "totalPrice" in CartItemDto
    // The value of "totalPrice" is calculated by calling cartItem.getTotalPrice() (custom method in CartItem)
    @Mapping(target = "totalPrice", expression = "java(cartItem.getTotalPrice())")
    CartItemDto toDto(CartItem cartItem);
}
