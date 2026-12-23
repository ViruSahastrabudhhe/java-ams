package com.dem_ams;

import com.dem_ams.dto.AddressRequest;
import com.dem_ams.dto.AddressResponse;
import com.dem_ams.dto.LeaseRequest;
import com.dem_ams.dto.LeaseResponse;
import com.dem_ams.enums.AddressType;
import com.dem_ams.enums.BillingType;
import com.dem_ams.enums.LeaseStatus;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import net.minidev.json.JSONArray;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
public class DemAmsAddressTests {

    @Autowired
    private RestTestClient client;

    private RestTestClient clientWithBasicAuth(String username, String password) {
        return client.mutate()
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    @Test
    void shouldReturnExistingAddress() {
        EntityExchangeResult<AddressResponse> result = clientWithBasicAuth("tenant", "pass123")
                .get()
                .uri("/api/addresses/120")
                .exchange()
                .expectStatus().isOk()
                .expectBody(AddressResponse.class)
                .returnResult();

        AddressResponse response = result.getResponseBody();
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(120L);
        assertThat(response.country()).isEqualTo("Philippines");
        assertThat(response.address_line()).isEqualTo("1234 Brgy. Address Here");
        assertThat(response.city()).isEqualTo("Pasig");
        assertThat(response.province()).isEqualTo("Metro Manila");
        assertThat(response.zip_code()).isEqualTo("4111");
        assertThat(response.street()).isEqualTo("Kapiolani St.");
        assertThat(response.address_type()).isEqualTo(AddressType.HOME);
        assertThat(response.user_id()).isEqualTo(12L);
        assertThat(response.created_at()).isEqualTo(LocalDateTime.parse("2026-05-01T00:37:27.614"));
        assertThat(response.updated_at()).isNull();
        assertThat(response.deleted_at()).isNull();
    }

    @Test
    void shouldNotReturnNonExistentAddress() {
        clientWithBasicAuth("tenant", "pass123")
                .get()
                .uri("/api/addresses/123123")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldNotAllowAccessToAddressTheyDoNotOwn() {
        clientWithBasicAuth("tenant", "pass123")
                .get()
                .uri("/api/addresses/121")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldReturnAListOfAddresses() {
        EntityExchangeResult<String> result = clientWithBasicAuth("admin", "password")
                .get()
                .uri("/api/addresses")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult();

        DocumentContext documentContext = JsonPath.parse(result.getResponseBody());
        int page = documentContext.read("$.page.totalElements");
        assertThat(page).isEqualTo(4);

        JSONArray addresses = documentContext.read("$._embedded.addressResponseList[*].id");
        assertThat(addresses).isNotNull();
        assertThat(addresses).containsExactlyInAnyOrder(120,121,122,123);
    }

    @Test
    void shouldReturnAPageOfAddresses() {
        EntityExchangeResult<String> result = clientWithBasicAuth("admin", "password")
                .get()
                .uri("/api/addresses?page=0&size=1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult();

        DocumentContext documentContext = JsonPath.parse(result.getResponseBody());
        int page = documentContext.read("$.page.size");
        assertThat(page).isEqualTo(1);

        JSONArray addresses = documentContext.read("$._embedded.addressResponseList[*].id");
        assertThat(addresses).isNotNull();
        assertThat(addresses).containsExactly(120);
    }

    @Test
    void shouldReturnAListOfAddressesForSpecificUser() {
        EntityExchangeResult<String> result = clientWithBasicAuth("tenant", "pass123")
                .get()
                .uri("/api/addresses")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult();

        DocumentContext documentContext = JsonPath.parse(result.getResponseBody());
        int page = documentContext.read("$.page.totalElements");
        assertThat(page).isEqualTo(2);

        JSONArray addresses = documentContext.read("$._embedded.addressResponseList[*].id");
        assertThat(addresses).isNotNull();
        assertThat(addresses).containsExactlyInAnyOrder(120,123);
    }

    @Test
    @DirtiesContext
    void shouldCreateNewAddress() {
        AddressRequest addressRequest = new AddressRequest(
                "Philippines", "1234 Sample Data", "San Pablo City", "Laguna",
                "4001", "1122 St Number Here", AddressType.HOME);

        EntityExchangeResult<AddressResponse> addressResponseResult = clientWithBasicAuth("notenant", "pass123")
                .post()
                .uri("/api/addresses")
                .body(addressRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AddressResponse.class)
                .returnResult();

        AddressResponse addressResponse = addressResponseResult.getResponseBody();
        assertThat(addressResponse).isNotNull();
        assertThat(addressResponse.id()).isNotNull();
        assertThat(addressResponse.country()).isEqualTo("Philippines");
        assertThat(addressResponse.address_line()).isEqualTo("1234 Sample Data");
        assertThat(addressResponse.city()).isEqualTo("San Pablo City");
        assertThat(addressResponse.province()).isEqualTo("Laguna");
        assertThat(addressResponse.zip_code()).isEqualTo("4001");
        assertThat(addressResponse.street()).isEqualTo("1122 St Number Here");
        assertThat(addressResponse.address_type()).isEqualTo(AddressType.HOME);
        assertThat(addressResponse.created_at()).isNotNull();
    }

    @Test
    @DirtiesContext
    void shouldUpdateExistingAddress() {
        AddressRequest addressRequest = new AddressRequest(
                "Philippines", "1235 Sample Data", "San Pablo City", "Laguna",
                "4001", "1122 St Number Here", AddressType.HOME);

        EntityExchangeResult<AddressResponse> addressResponseResult = clientWithBasicAuth("tenant", "pass123")
                .put()
                .uri("/api/addresses/120")
                .body(addressRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(AddressResponse.class)
                .returnResult();

        AddressResponse addressResponse = addressResponseResult.getResponseBody();
        assertThat(addressResponse).isNotNull();
        assertThat(addressResponse.id()).isNotNull();
        assertThat(addressResponse.country()).isEqualTo("Philippines");
        assertThat(addressResponse.address_line()).isEqualTo("1235 Sample Data");
        assertThat(addressResponse.city()).isEqualTo("San Pablo City");
        assertThat(addressResponse.province()).isEqualTo("Laguna");
        assertThat(addressResponse.zip_code()).isEqualTo("4001");
        assertThat(addressResponse.street()).isEqualTo("1122 St Number Here");
        assertThat(addressResponse.address_type()).isEqualTo(AddressType.HOME);
        assertThat(addressResponse.created_at()).isNotNull();
        assertThat(addressResponse.updated_at()).isNotNull();
    }

    @Test
    void shouldNotUpdateNonExistentAddress() {
        AddressRequest addressRequest = new AddressRequest(
                "Philippines", "1235 Sample Data", "San Pablo City", "Laguna",
                "4001", "1122 St Number Here", AddressType.HOME);

        clientWithBasicAuth("tenant", "pass123")
                .put()
                .uri("/api/addresses/4040")
                .body(addressRequest)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldNotUpdateAddressTheyDoNotOwn() {
        AddressRequest addressRequest = new AddressRequest(
                "Philippines", "1235 Sample Data", "San Pablo City", "Laguna",
                "4001", "1122 St Number Here", AddressType.HOME);

        clientWithBasicAuth("tenant", "pass123")
                .put()
                .uri("/api/addresses/122")
                .body(addressRequest)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DirtiesContext
    void shouldDeleteExistingAddress() {
        clientWithBasicAuth("tenant", "pass123")
                .delete()
                .uri("/api/addresses/120")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void shouldNotDeleteNonExistentAddress() {
        clientWithBasicAuth("tenant", "pass123")
                .delete()
                .uri("/api/addresses/4041")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldNotDeleteAddressTheyDoNotOwn() {
        clientWithBasicAuth("tenant", "pass123")
                .delete()
                .uri("/api/addresses/122")
                .exchange()
                .expectStatus().isNotFound();
    }
}
