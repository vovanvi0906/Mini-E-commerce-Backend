package com.vovanvi.ecommerce.service;

import com.vovanvi.ecommerce.dto.ProductRequest;
import com.vovanvi.ecommerce.entity.Category;
import com.vovanvi.ecommerce.entity.Product;
import com.vovanvi.ecommerce.repository.CategoryRepository;
import com.vovanvi.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        Category category = getCategoryOrThrow(request.getCategoryId());

        Product product = new Product();
        applyProductData(product, request, category);
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts(String name, Long categoryId) {
        String normalizedName = normalizeOptionalText(name);

        if (categoryId != null) {
            validateCategoryExists(categoryId);
        }

        if (normalizedName != null && categoryId != null) {
            return productRepository.findByNameContainingIgnoreCaseAndCategory_IdOrderByIdAsc(normalizedName, categoryId);
        }

        if (normalizedName != null) {
            return productRepository.findByNameContainingIgnoreCaseOrderByIdAsc(normalizedName);
        }

        if (categoryId != null) {
            return productRepository.findByCategory_IdOrderByIdAsc(categoryId);
        }

        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @Transactional
    public Product updateProduct(Long id, ProductRequest request) {
        Product existingProduct = getProductById(id);
        Category category = getCategoryOrThrow(request.getCategoryId());

        applyProductData(existingProduct, request, category);
        return productRepository.save(existingProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    private void applyProductData(Product product, ProductRequest request, Category category) {
        product.setName(normalizeRequiredText(request.getName(), "Product name must not be blank"));
        product.setDescription(normalizeOptionalText(request.getDescription()));
        product.setImageUrl(normalizeOptionalText(request.getImageUrl()));
        product.setPrice(validatePrice(request.getPrice()));
        product.setStock(validateStock(request.getStock()));
        product.setCategory(category);
    }

    private Category getCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private void validateCategoryExists(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        }
    }

    private String normalizeRequiredText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private BigDecimal validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price must be greater than 0");
        }
        return price;
    }

    private Integer validateStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock must be greater than or equal to 0");
        }
        return stock;
    }
}
