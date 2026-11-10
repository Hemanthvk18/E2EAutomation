package api.builder;

import api.model.common.Product;
import api.model.request.AddToCartRequest;
import utilities.FileConstants;
import utilities.JsonReader;

import java.util.HashMap;
import java.util.Map;

public class AddToCartRequestBulider {

    private static final JsonReader jsonReader = new JsonReader(FileConstants.API_DATA);

    private AddToCartRequestBulider() {
        // Private constructor to prevent instantiation
    }

    public static AddToCartRequest build(String userId, String productName) {

        AddToCartRequest request = new AddToCartRequest();
        // User ID
        request._id = userId;

        // Create Product object
        Product product = new Product();

        // Populate ProductID and Product Name
        product.productName = jsonReader.getNestedValue("productName", productName.trim(), "productName");
        product._id = jsonReader.getNestedValue("productName", productName.trim(), "id");
        product.productPrice = Integer.parseInt(jsonReader.getNestedValue("productName", productName.trim(), "productPrice"));

        //others
        product.__v = 0;
        product.productRating = "0";
        product.productTotalOrders = "0";
        product.productStatus = true;
        product.productCategory = "electronics";
        product.productSubCategory = "mobiles";
        product.productDescription = "Apple phone";
        product.productImage = "https://rahulshettyacademy.com/api/ecom/uploads/productImage_1767959265156.jpg";
        product.productFor = "women";
        product.productAddedBy = "admin";

        // Attach Product to request
        request.product = product;

        return request;
    }

}
