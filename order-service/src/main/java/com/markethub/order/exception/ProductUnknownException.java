package com.markethub.order.exception;

public class ProductUnknownException extends RuntimeException{
    public ProductUnknownException(Long productId) {
        super("Produit introuvable : " + productId);
    }
}
