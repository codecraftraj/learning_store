package com.selflearning.store.controller;

import com.selflearning.store.dtos.AddItemToCartRequest;
import com.selflearning.store.dtos.CartItemDto;
import com.selflearning.store.dtos.UpdateQuantity;
import com.selflearning.store.exceptions.CartNotFound;
import lombok.AllArgsConstructor;
import com.selflearning.store.dtos.CartDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.selflearning.store.services.CartServices;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.UUID;
import java.util.prefs.BackingStoreException;

@AllArgsConstructor
@RestController
@RequestMapping("/carts")
public class CartController {

    // Injecting dependencies using constructor injection
    private final CartServices cartServices;

    // ===================== Create Cart =====================
    @PostMapping()
    public ResponseEntity<CartDto> createCart(
            UriComponentsBuilder uriBuilder){
        var cart = cartServices.createCart();
        var uri =  uriBuilder.path("/carts/{id}").buildAndExpand(cart.getId()).toUri();
        return ResponseEntity.created(uri).body(cart);
    }

    // ===================== Get Cart By UUID =====================
    @GetMapping("/{id}")
    public CartDto getCart(
            @PathVariable UUID id){
        return cartServices.getCart(id);
    }

    // ===================== Add Product To Existing Cart =====================
    @PostMapping("/{cart_id}/items")
    public ResponseEntity<CartItemDto> addItemToCart(
            @PathVariable UUID cart_id,
            @RequestBody AddItemToCartRequest  request){
        var cartItemDto = cartServices.addProduct(cart_id,request.getProductId());
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItemDto);
    }

    // =====================  Updating a Cart Item =====================
    @PutMapping("/{cart_id}/items/{product_id}")
    public ResponseEntity<CartItemDto> updateCartItem(
            @PathVariable UUID cart_id,
            @PathVariable Long product_id,
            @RequestBody UpdateQuantity request){
        var cartItemDto = cartServices.undateProduct(cart_id,product_id,request.getQuantity());
        return ResponseEntity.ok(cartItemDto);
    }

    // =====================  Removing a Product from the Cart =====================
    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartItemDto> deleteCartItem(
            @PathVariable UUID cartId,
            @PathVariable Long productId){
        cartServices.removeProduct(cartId,productId);
        return ResponseEntity.noContent().build();
    }

    // =====================  Clearing a Cart =====================
    @DeleteMapping("/{cartId}/items")
    public ResponseEntity<CartItemDto> cleanCart(
            @PathVariable UUID cartId){
        cartServices.cleanCart(cartId);
        return ResponseEntity.noContent().build();
    }





























    // ===================== Global Exception Handling ================================
    // ===================== User Not Exist With ID =====================
    @ExceptionHandler(CartNotFound.class)
    public ResponseEntity<Map<String,String>> cartNotFound(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message","Cart not found with the given id"));
    }

    // ===================== Bad Request =====================
    @ExceptionHandler(BackingStoreException.class)
    public ResponseEntity<Map<String,String>> badRequest(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message","Please check the payload"));
    }
}
