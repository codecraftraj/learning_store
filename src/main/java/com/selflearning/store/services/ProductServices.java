package com.selflearning.store.services;

import com.selflearning.store.dtos.ProductDto;
import com.selflearning.store.dtos.UserDto;
import com.selflearning.store.entities.Category;
import com.selflearning.store.entities.Product;
import com.selflearning.store.exceptions.CategoryNotFound;
import com.selflearning.store.exceptions.ProductNotFound;
import com.selflearning.store.mapping.ProductMapper;
import com.selflearning.store.repositories.CategoryRepository;
import com.selflearning.store.repositories.ProductRepository;
import com.selflearning.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProductServices {
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private ProductRepository productRepository;
    private UserRepository userRepository;

    // ===================== GET ALL PRODUCT =====================
    public Iterable<ProductDto> getAllProducts(Byte category_id){
        if(category_id == null){
            return productRepository.findAll().stream().map(productMapper::toDto).toList();
        } else {
            return productRepository.findAllByCategory_Id(category_id).stream().map(productMapper::toDto).toList();
        }
    }

    // ===================== GET PRODUCT BY ID =====================
    public ProductDto getProductById(Long id){

        return productMapper.toDto(productRepository.findById(id).get());
    }

    // ===================== ADD PRODUCT =====================
    public ProductDto addProduct(ProductDto productDto){
        var category = checkCategoryExists(productDto.getCategoryId());
        var product = productMapper.toEntity(productDto);
        product.setCategory(category);
        productRepository.save(product);
        return productMapper.toDto(product);
    }

    // ===================== UPDATE PRODUCT =====================
    public ProductDto updateProduct(ProductDto productDto, Long id){
        var category = checkCategoryExists(productDto.getCategoryId());
        var product = productRepository.findById(id).get();
        productMapper.update(productDto, product);
        productRepository.save(product);
        product.setCategory(category);
        return productMapper.toDto(product);
    }

    // ===================== DELETE PRODUCT =====================
    public void deleteProduct(Long id){
        var product = productRepository.findById(id).orElse(null);
        if (product == null){
            throw new ProductNotFound();
        } else {
            productRepository.delete(product);
        }
    }

    // ===================== CHECK EXISTENCE OF PRODUCT BY ID =====================
    public Product checkProductExists(Long id){
        Product product = productRepository.findById(id).orElse(null);
        if(product == null){
            throw new ProductNotFound();
        } else  {
            return product;
        }
    }

    // ===================== CHECK EXISTENCE OF CATEGORY BY ID =====================
    public Category checkCategoryExists(Byte id){
        Category category = categoryRepository.findById(id).orElse(null);
        if(category == null){
            throw new CategoryNotFound();
        }
        return category;
    }

}
