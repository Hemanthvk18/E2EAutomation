package api.builder;

import api.model.request.CreateOrderRequest;
import api.model.common.Orders;
import utilities.FileConstants;
import utilities.JsonReader;

import java.util.ArrayList;
import java.util.List;

public class CreateOrderRequestBuilder {
    private static final JsonReader jsonReader = new JsonReader(FileConstants.API_DATA);

    private CreateOrderRequestBuilder() {
        // Private constructor to prevent instantiation
    }

    public static CreateOrderRequest build(String country, List<String> productNames) {
        if (productNames == null || productNames.isEmpty()) {
            throw new IllegalArgumentException("At least one product is required to create an order");
        }

        CreateOrderRequest request = new CreateOrderRequest();
        request.orders = new ArrayList<>();

        for (String productName : productNames) {
            String normalizedProductName = productName.trim();
            Orders order = new Orders();
            order.country = country;
            order.productOrderedId = jsonReader.getNestedValue(
                    "productName", normalizedProductName, "id");
            request.orders.add(order);
        }

        return request;
    }
}
