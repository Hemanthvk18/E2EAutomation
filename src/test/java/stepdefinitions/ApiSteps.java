package stepdefinitions;

import api.constants.ContextKeys;
import api.model.response.CreateOrderResponse;
import api.service.AddToCartService;
import api.service.CreateOrderService;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import managers.TestContextManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import pages.CartPage;
import pages.ConfirmPage;
import utilities.AllureUtility;
import utilities.CustomStringUtils;

import java.util.List;

public class ApiSteps {
    private static final Logger logger = LoggerFactory.getLogger(ApiSteps.class);

    private final AddToCartService addToCartService;
    private final CreateOrderService createOrderService;

    private final TestContextManager context;

    public ApiSteps(TestContextManager context) {
        this.context = context;
        this.addToCartService= new AddToCartService(context);
        this.createOrderService=new CreateOrderService(context);
    }


    @Given("user adds product to cart using API")
    public void userAddsProductToCartUsingAPI(DataTable dataTable) {
        List<String> productNames = dataTable.asList(String.class);
        Assert.assertFalse(productNames.isEmpty(), "At least one product is required");
        context.put("addedProducts", productNames);

        String userId = context.getUserId();
        Assert.assertNotNull(userId, "User ID missing; API login must complete before adding products");
        for (String productName : productNames) {
            String normalizedProductName = productName.trim();
            Assert.assertFalse(normalizedProductName.isEmpty(), "Product name must not be blank");
            addToCartService.addToCart(userId, normalizedProductName);
            logger.info("Product added to cart successfully using API for product : {}", normalizedProductName);
        }

    }

    @Then("user places order using API")
    public void userPlacesOrderUsingAPI() {
        //added products in cart
        List<String> addedProducts = CustomStringUtils.convertToStringList(context.get("addedProducts"));

        Assert.assertNotNull(addedProducts, "No products found in scenario context");
        Assert.assertFalse(addedProducts.isEmpty(), "At least one product is required to place an order");
        CreateOrderResponse response = createOrderService.createOrder("India", addedProducts);
        Assert.assertEquals(response.message, "Order Placed Successfully",
                "Unexpected create-order API response");
        logger.info("Order placed successfully using API for products: {}", addedProducts);
    }

//    @Given("user adds product to cart using API and validate the same product in UI")
//    public void userAddsProductToCartUsingAPIAndValidateTheSameProductInUI(
//            DataTable dataTable) {
//
//        List<String> productNames = dataTable.asList(String.class);
//
//        context.put("addedProducts", productNames);
//
//        for (String productName : productNames) {
//
//            Product product = products.stream()
//                    .filter(p ->
//                            p.productName.equalsIgnoreCase(
//                                    productName.trim()
//                            )
//                    )
//                    .findFirst()
//                    .orElseThrow(() ->
//                            new RuntimeException(
//                                    "Product not found: " + productName
//                            ));
//
//            addToCartService.addToCart(context.get(ContextKeys.USER_ID).toString(), product);
//        }
//
//        context.getDriver()
//                .navigate()
//                .to("https://rahulshettyacademy.com/client/#/dashboard/cart");
//
//        context.getDriver().navigate().refresh();
//        context.getCustomActions().waitForPageLoad();
//
//        for (String productName : productNames) {
//
//            Assert.assertTrue(
//                    cartPage.verifyProductsPresence(productName.trim()),
//                    "Product not present in cart page: " + productName
//            );
//        }
//
//        AllureUtility.captureScreenshot(
//                context.getDriver(),
//                "Added Products in Cart"
//        );
//    }

    @Given("user adds product to cart using API and validate the same product in UI")
    public void userAddsProductToCartUsingAPIAndValidateTheSameProductInUI(DataTable dataTable) throws InterruptedException {
        List<String> productNames = dataTable.asList(String.class);
        context.put("addedProducts", productNames);
        CartPage cartPage = context.getPageObjectManager().getCartPage();

        // Add products to cart using API and validate response
        for(String productName:productNames) {

            addToCartService.addToCart(context.get(ContextKeys.USER_ID).toString(), productName);

            logger.info("Product added to cart successfully using API for product : {}", productName);
        }
        // Navigate to cart page
        context.getDriver().navigate().to("https://rahulshettyacademy.com/client/#/dashboard/cart");
        context.getDriver().navigate().refresh(); // To ensure latest cart data is fetched, can be replaced with better wait
        context.getCustomActions().waitForPageLoad();
        // Verify products are present in cart page
        for (String product : productNames) {
            Assert.assertTrue(cartPage.verifyProductsPresence(product.trim()), "Product not present in cart page, Product Name : " + product);
        }
        AllureUtility.captureScreenshot(context.getDriver(), "Added Products in Cart");
    }

    @Then("user places order using API and validate the same order in UI")
    public void userPlacesOrderUsingAPIAndValidateTheSameOrderInUI() {

        //added products in cart
        List<String> addedProducts = CustomStringUtils.convertToStringList(context.get("addedProducts"));

        CreateOrderResponse response = createOrderService.createOrder("India", addedProducts);
        Assert.assertEquals(response.message, "Order Placed Successfully",
                "Unexpected create-order API response");

        // Navigate to thank page
        ConfirmPage confirmPage = context.getPageObjectManager().getConfirmPage();
        context.getDriver().navigate().to("https://rahulshettyacademy.com/client/#/dashboard/thanks");
        context.getDriver().navigate().refresh(); // To ensure latest cart data is fetched, can be replaced with better wait
        context.getCustomActions().waitForPageLoad();

        //Verify order confirmation message in UI
        Assert.assertEquals(confirmPage.getOrderSuccessMessage(),"THANKYOU FOR THE ORDER.");
        logger.info("Order placed successfully using API for product : {}", addedProducts);

        //Save order number for future reference and log to allure
//        String orderNumber = confirmPage.getOrderNumber();
//        context.put( "OrderNumber", orderNumber);
//        AllureUtility.addSubStepForData("Order Number", addedProducts + "_orderNumber", orderNumber);

        AllureUtility.captureScreenshot(context.getDriver(), "Added Products in Cart");

    }
}
