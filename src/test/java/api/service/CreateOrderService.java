package api.service;

import api.builder.CreateOrderRequestBuilder;
import api.client.CreateOrderClient;
import api.constants.ContextKeys;
import api.model.request.CreateOrderRequest;
import api.model.response.CreateOrderResponse;
import api.validator.CreateOrderValidator;
import managers.TestContextManager;
import utilities.AllureUtility;

import java.util.List;

public class CreateOrderService {

    private final TestContextManager context;

    private final CreateOrderClient client = new CreateOrderClient();

    public CreateOrderService(TestContextManager context) {
        this.context = context;
    }

    public CreateOrderResponse createOrder(String country, List<String> productNames) {

        CreateOrderRequest request = CreateOrderRequestBuilder.build(country, productNames);

        CreateOrderResponse response= client.createOrder(request);

        CreateOrderValidator.validate(response);

        addAllureReport(response);

        saveContext(response);
        return response;

    }

    private void addAllureReport(CreateOrderResponse response) {
        AllureUtility.addSubStepForData("Order Status",
                "Message", response.message);

        AllureUtility.addSubStepForData("Order Status",
                "Order ID", String.valueOf(response.orders));
    }

    private void saveContext(CreateOrderResponse response) {
        context.put(ContextKeys.ORDER_ID, response.orders);
    }
}
