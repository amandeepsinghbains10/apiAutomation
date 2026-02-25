package com.springboot;

import com.springboot.framework.client.MockServerClient;
import com.springboot.framework.client.OfferApiClient;
import com.springboot.framework.model.ApiResponsePayload;
import com.springboot.framework.model.ApplyOfferRequestPayload;
import com.springboot.framework.model.ApplyOfferResponsePayload;
import com.springboot.framework.model.OfferRequestPayload;
import com.springboot.framework.spec.ApiSpecFactory;
import io.restassured.RestAssured;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.Collections;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class CartOfferOfferRulesTests {

    private static OfferApiClient offerApiClient;
    private static MockServerClient mockServerClient;

    @BeforeClass
    public static void setupSuite() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        offerApiClient = new OfferApiClient(ApiSpecFactory.appSpec());
        mockServerClient = new MockServerClient(ApiSpecFactory.mockSpec());

        // Make mock setup deterministic for user segment lookups.
        mockServerClient.clearUserSegmentMocks();
        mockServerClient.mockUserSegment(1, "p1");
        mockServerClient.mockUserSegment(2, "p2");
    }

    @Test
    public void tc_01_verifyDiscountAppliedWhenUserSegmentMatchesOffer() {
        addOfferAndAssertSuccess(new OfferRequestPayload(1, "FLATX", 20, Collections.singletonList("p1")));

        ApplyOfferResponsePayload response =
                offerApiClient.applyOffer(new ApplyOfferRequestPayload(100, 1, 1));

        Assert.assertEquals("TC_01 failed: expected cart_value = 80", 80, response.getCart_value());
    }

    @Test
    public void tc_02_verifyNoDiscountWhenSegmentDoesNotMatch() {
        addOfferAndAssertSuccess(new OfferRequestPayload(1, "FLATX", 20, Collections.singletonList("p1")));

        ApplyOfferResponsePayload response =
                offerApiClient.applyOffer(new ApplyOfferRequestPayload(100, 2, 1));

        Assert.assertEquals("TC_02 failed: expected cart_value = 100", 100, response.getCart_value());
    }

    @Test
    public void tc_03_verifyFlatAmountDiscountCalculation() {
        addOfferAndAssertSuccess(new OfferRequestPayload(2, "FLATX", 30, Collections.singletonList("p1")));

        ApplyOfferResponsePayload response =
                offerApiClient.applyOffer(new ApplyOfferRequestPayload(100, 1, 2));

        Assert.assertEquals("TC_03 failed: expected cart_value = 70", 70, response.getCart_value());
    }

    @Test
    public void tc_04_verifyPercentageDiscountCalculation() {
        addOfferAndAssertSuccess(new OfferRequestPayload(2, "FLATX%", 20, Collections.singletonList("p2")));

        ApplyOfferResponsePayload response =
                offerApiClient.applyOffer(new ApplyOfferRequestPayload(100, 2, 2));

        Assert.assertEquals("TC_04 failed: expected cart_value = 80", 80, response.getCart_value());
    }

    private void addOfferAndAssertSuccess(OfferRequestPayload offerRequestPayload) {
        ApiResponsePayload response = offerApiClient.createOffer(offerRequestPayload);
        Assert.assertEquals("Offer creation should return success", "success", response.getResponse_msg());
    }
}
