package com.prince.ecommApp.service;

import java.util.List;
import java.util.UUID;
import java.io.IOException;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.prince.ecommApp.model.Product;
import com.prince.ecommApp.model.ProductPage;
import com.prince.ecommApp.repository.ProductReposity;

@Service
public class ProductService {

    @Autowired
    ProductReposity productReposity;

    public Product addProduct(Product prod){
        return productReposity.save(prod);
    }

    public Product addProduct(Product product, MultipartFile imageFile) throws IOException {
        product.setImageName(imageFile.getOriginalFilename());
        product.setImageType(imageFile.getContentType());
        product.setImageData(imageFile.getBytes());
        return productReposity.save(product);
    }

    public Product updateProduct(UUID prodId, Product updatedProduct,MultipartFile imageFile) throws IOException{
        Product product = productReposity.findById(prodId) .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with id: " + prodId));;

        product.setName(updatedProduct.getName());
        product.setDesc(updatedProduct.getDesc());
        product.setBrand(updatedProduct.getBrand());
        product.setPrice(updatedProduct.getPrice());
        product.setCategory(updatedProduct.getCategory());
        product.setAvailable(updatedProduct.isAvailable());
        product.setQuantity(updatedProduct.getQuantity());
        product.setImageName(imageFile.getOriginalFilename());
        product.setImageType(imageFile.getContentType());
        product.setImageData(imageFile.getBytes());
        return productReposity.save(product);
    }

    public Product geProduct(UUID prodId){
        return productReposity.findById(prodId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with id: " + prodId));
    }

     public ProductPage geProductx(String name, String brand, String category,
                                   Boolean available, int limit, int offset){
        Specification<Product> specification = Specification.allOf();

        if (name != null && !name.isBlank()) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                            "%" + name.toLowerCase() + "%"));
        }
        if (brand != null && !brand.isBlank()) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("brand")),
                            "%" + brand.toLowerCase() + "%"));
        }
        if (category != null && !category.isBlank()) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("category")),
                            "%" + category.toLowerCase() + "%"));
        }
        if (available != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("available"), available));
        }

        List<Product> products = productReposity.findAll(specification);
        int fromIndex = Math.min(offset, products.size());
        int toIndex = Math.min(fromIndex + limit, products.size());
        return new ProductPage(products.subList(fromIndex, toIndex), products.size());
    }

    public void deleteProduct(UUID prodId){
        Product product = productReposity.findById(prodId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with id: " + prodId));
        productReposity.delete(product);
    }
}
