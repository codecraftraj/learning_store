package com.selflearning.store.services;

import com.selflearning.store.dtos.AddItemToCartRequest;
import com.selflearning.store.dtos.CartDto;
import com.selflearning.store.dtos.CartItemDto;
import com.selflearning.store.dtos.UpdateQuantity;
import com.selflearning.store.entities.Cart;
import com.selflearning.store.exceptions.BadRequest;
import com.selflearning.store.exceptions.CartNotFound;
import com.selflearning.store.exceptions.ProductNotFound;
import com.selflearning.store.mapping.CartMapper;
import com.selflearning.store.mapping.ProductMapper;
import com.selflearning.store.repositories.CartRepository;
import com.selflearning.store.repositories.CategoryRepository;
import com.selflearning.store.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CartServices {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // ===================== Create Cart =====================
    public CartDto createCart(){
        var cart = new Cart();
        cartRepository.save(cart);
        return cartMapper.toDto(cart);
    }

    // ===================== Get Cart By UUID =====================
    public CartDto getCart(UUID cart_id){
        var cart = cartRepository.getCartWithItem(cart_id).orElse(null);
        if(cart == null){
            throw new CartNotFound();
        }
        return cartMapper.toDto(cart);
    }

    // ===================== Add Product To Existing Cart =====================
    public CartItemDto addProduct(UUID cart_id, Long productId){
        var cart = cartRepository.getCartWithItem(cart_id).orElse(null);
        if(cart == null){
            throw new CartNotFound();
        }
        var product = productRepository.findById(productId).orElse(null);
        if(product == null){
            throw new ProductNotFound();
        }
        var cartItem = cart.addCartItem(product);
        cartRepository.save(cart);
        return cartMapper.toDto(cartItem);
    }

    // =====================  Updating a Cart Item =====================
    public CartItemDto undateProduct(UUID cart_id, Long product_id, Integer quantity){
        if(!(quantity != 0 && quantity <= 100)){
            throw new BadRequest();
        }
        var cart = cartRepository.getCartWithItem(cart_id).orElse(null);
        if(cart == null){
            throw new CartNotFound();
        }
       var cartItem = cart.getItem(product_id);
        if(cartItem == null){
            throw new ProductNotFound();
        }
        cartItem.setQuantity(quantity);
        cartRepository.save(cart);
        return cartMapper.toDto(cartItem);
    }

    // =====================  Removing a Product from the Cart =====================
    public void removeProduct(UUID cart_id, Long product_id){
        var cart = cartRepository.getCartWithItem(cart_id).orElse(null);
        if(cart == null){
            throw new CartNotFound();
        }
        var cartItem = cart.getItem(product_id);
        if(cartItem == null){
            throw new ProductNotFound();
        }
        cart.getItems().remove(cartItem);
        cartRepository.save(cart);
    }

    // =====================  Clearing a Cart =====================
    public void cleanCart(UUID cart_id){
        var cart = cartRepository.getCartWithItem(cart_id).orElse(null);
        if(cart == null){
            throw new CartNotFound();
        }
        cart.cleanCartItems();
        cartRepository.save(cart);
    }
}
