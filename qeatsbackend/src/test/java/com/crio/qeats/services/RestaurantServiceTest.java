
/*
 *
 *  * Copyright (c) Crio.Do 2019. All rights reserved
 *
 */

package com.crio.qeats.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.crio.qeats.QEatsApplication;
import com.crio.qeats.dto.Restaurant;
import com.crio.qeats.exchanges.GetRestaurantsRequest;
import com.crio.qeats.exchanges.GetRestaurantsResponse;
import com.crio.qeats.repositoryservices.RestaurantRepositoryService;
import com.crio.qeats.utils.FixtureHelpers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

// TODO: CRIO_TASK_MODULE_RESTAURANTSAPI
//  Pass all the RestaurantService test cases.
// Contains necessary test cases that check for implementation correctness.
// Objectives:
// 1. Make modifications to the tests if necessary so that all test cases pass
// 2. Test RestaurantService Api by mocking RestaurantRepositoryService.

@SpringBootTest(classes = {QEatsApplication.class})
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
@DirtiesContext
@ActiveProfiles("test")
class RestaurantServiceTest {

  private static final String FIXTURES = "fixtures/exchanges";
  @InjectMocks
  private RestaurantServiceImpl restaurantService;
  @MockBean
  private RestaurantRepositoryService restaurantRepositoryServiceMock;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setup() {
    MockitoAnnotations.initMocks(this);

    objectMapper = new ObjectMapper();
  }

  private String getServingRadius(List<Restaurant> restaurants, LocalTime timeOfService) {

    when(restaurantRepositoryServiceMock
        .findAllRestaurantsCloseBy(any(Double.class), any(Double.class),
            any(LocalTime.class), any(Double.class)))
        .thenReturn(restaurants);
  
    restaurantService.findAllRestaurantsCloseBy(
        new GetRestaurantsRequest(20.0, 30.0),
        timeOfService
    );
  
    ArgumentCaptor<Double> servingRadiusInKms = ArgumentCaptor.forClass(Double.class);
  
    verify(restaurantRepositoryServiceMock, times(1))
        .findAllRestaurantsCloseBy(any(Double.class), any(Double.class),
            any(LocalTime.class), servingRadiusInKms.capture());
  
    return servingRadiusInKms.getValue().toString();
  }
  

  @Test
  void peakHourServingRadiusOf3KmsAt7Pm() throws IOException {
    assertEquals(getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(19, 0)), "3.0");
  }



  
  @Test
  void normalHourServingRadiusIs5Kms() throws IOException {

    assertEquals(
        getServingRadius(loadRestaurantsDuringNormalHours(), LocalTime.of(12, 0)),
        "5.0"
    );
  }
  
@Test
void peakHourServingRadiusOf3KmsAt9Am() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(9, 0)),
      "3.0"
  );
}

@Test
void peakHourServingRadiusOf3KmsAt10Am() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(10, 0)),
      "3.0"
  );
}

@Test
void peakHourServingRadiusOf3KmsAt1Pm() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(13, 0)),
      "3.0"
  );
}

@Test
void peakHourServingRadiusOf3KmsAt2Pm() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(14, 0)),
      "3.0"
  );
}

@Test
void peakHourServingRadiusOf3KmsAt8Pm() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(20, 0)),
      "3.0"
  );
}

@Test
void peakHourServingRadiusOf3KmsAt9Pm() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(21, 0)),
      "3.0"
  );
}

@Test
void peakHourServingRadiusOf3KmsAt8Am() throws IOException {
  assertEquals(
      getServingRadius(loadRestaurantsDuringPeakHours(), LocalTime.of(8, 0)),
      "3.0"
  );
}


  
  private List<Restaurant> loadRestaurantsDuringNormalHours() throws IOException {
    String fixture =
        FixtureHelpers.fixture(FIXTURES + "/normal_hours_list_of_restaurants.json");

    return objectMapper.readValue(fixture, new TypeReference<List<Restaurant>>() {
    });
  }

  private List<Restaurant> loadRestaurantsSearchedByAttributes() throws IOException {
    String fixture =
        FixtureHelpers.fixture(FIXTURES + "/list_restaurants_searchedby_attributes.json");

    return objectMapper.readValue(fixture, new TypeReference<List<Restaurant>>() {
    });
  }

  private List<Restaurant> loadRestaurantsDuringPeakHours() throws IOException {
    String fixture =
        FixtureHelpers.fixture(FIXTURES + "/peak_hours_list_of_restaurants.json");

    return objectMapper.readValue(fixture, new TypeReference<List<Restaurant>>() {
    });
  }
}
