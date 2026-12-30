package com.prince.ecommApp.model;

import java.util.List;

public record ProductPage(List<Product> content, long total) {
}
