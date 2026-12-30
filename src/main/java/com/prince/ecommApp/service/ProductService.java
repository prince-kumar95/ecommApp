package com.prince.ecommApp.service;

import java.util.List;
import java.util.UUID;
import java.io.IOException;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.prince.ecommApp.model.Product;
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

     public List<Product> geProductx(){
        return productReposity.findAll();
    }

    public void deleteProduct(UUID prodId){
        Product product = productReposity.findById(prodId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with id: " + prodId));
        productReposity.delete(product);
    }
}
