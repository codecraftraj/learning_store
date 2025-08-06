package com.selflearning.store.controller;

import com.selflearning.store.dtos.ProductDto;
import com.selflearning.store.exceptions.CategoryNotFound;
import com.selflearning.store.exceptions.ProductNotFound;
import com.selflearning.store.services.ProductServices;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {
    private final ProductServices productServices;

    // Injecting dependencies using constructor injection

    // ===================== GET ALL PRODUCT =====================
    @GetMapping
    public Iterable<ProductDto> getAllProducts(
            @RequestParam(required = false, defaultValue = "") Byte category_id
    ){
        return productServices.getAllProducts(category_id);
    }

    // ===================== GET PRODUCT BY ID =====================
    @GetMapping("/{id}")
    public ProductDto getProductById(@PathVariable("id") Long id){
        return productServices.getProductById(id);
    }

    // ===================== Add New PRODUCT =====================
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody ProductDto productDto,
            UriComponentsBuilder uriBuilder){
        productServices.addProduct(productDto);
        var uri  = uriBuilder.path("/products/{id}").buildAndExpand(productDto.getId()).toUri();
        return ResponseEntity.created(uri).body(productDto);
    }

    // ===================== UPDATE PRODUCT =====================
    @PostMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDto request){
        var updatedProduct = productServices.updateProduct(request,id);
        return ResponseEntity.ok().body(updatedProduct);
    }

    // ===================== DELETE PRODUCT =====================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id){
        productServices.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ===================== Global Exception Handling ================================

    // ===================== Product Not Found =====================
    @ExceptionHandler(ProductNotFound.class)
    public ResponseEntity<Map<String, String>> productNotFound(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message","Product not found with the given id"));
    }

    // ===================== Bad Request =====================
    @ExceptionHandler(CategoryNotFound.class)
    public ResponseEntity<Map<String, String>> categoryNotFound(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message","Category not found"));
    }

}
