
/*
 *
 *  * Copyright (c) Crio.Do 2019. All rights reserved
 *
 */

package com.crio.qeats.services;

import com.crio.qeats.dto.Restaurant;
import com.crio.qeats.exchanges.GetRestaurantsRequest;
import com.crio.qeats.exchanges.GetRestaurantsResponse;
import com.crio.qeats.repositoryservices.RestaurantRepositoryService;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class RestaurantServiceImpl implements RestaurantService {

  private final Double peakHoursServingRadiusInKms = 3.0;
  private final Double normalHoursServingRadiusInKms = 5.0;
  @Autowired
  private RestaurantRepositoryService restaurantRepositoryService;

  private double distanceInKm(
    double lat1, double lon1, double lat2, double lon2) {

  final int EARTH_RADIUS = 6371; // km

  double dLat = Math.toRadians(lat2 - lat1);
  double dLon = Math.toRadians(lon2 - lon1);

  double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
      + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
      * Math.sin(dLon / 2) * Math.sin(dLon / 2);

  double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return EARTH_RADIUS * c;
}


  // TODO: CRIO_TASK_MODULE_RESTAURANTSAPI - Implement findAllRestaurantsCloseby.
  // Check RestaurantService.java file for the interface contract.
  // @Override
  // public GetRestaurantsResponse findAllRestaurantsCloseBy(
  //     GetRestaurantsRequest getRestaurantsRequest, LocalTime currentTime) {


  //    return null;
  // }
  //@Override
// public GetRestaurantsResponse findAllRestaurantsCloseBy(
//     GetRestaurantsRequest getRestaurantsRequest, LocalTime currentTime) {

//   Double servingRadiusInKms;

//   // Peak hour is exactly 7 PM
//   if (currentTime.equals(LocalTime.of(19, 0))) {
//     servingRadiusInKms = peakHoursServingRadiusInKms;
//   } else {
//     servingRadiusInKms = normalHoursServingRadiusInKms;
//   }

//   List<Restaurant> restaurants =
//       restaurantRepositoryService.findAllRestaurantsCloseBy(
//           getRestaurantsRequest.getLatitude(),
//           getRestaurantsRequest.getLongitude(),
//           currentTime,
//           servingRadiusInKms
//       );

//   GetRestaurantsResponse response = new GetRestaurantsResponse();
//   response.setRestaurants(restaurants);
//   return response;
@Override
public GetRestaurantsResponse findAllRestaurantsCloseBy(
    GetRestaurantsRequest request, LocalTime currentTime) {

  Double servingRadiusInKms =
      isPeakHour(currentTime)
          ? peakHoursServingRadiusInKms
          : normalHoursServingRadiusInKms;

  List<Restaurant> restaurants =
      restaurantRepositoryService.findAllRestaurantsCloseBy(
          request.getLatitude(),
          request.getLongitude(),
          currentTime,
          servingRadiusInKms
      );

  GetRestaurantsResponse response = new GetRestaurantsResponse();
  response.setRestaurants(restaurants);
  return response;
}
private boolean isPeakHour(LocalTime time) {

  // Morning peak: 8 AM – 10 AM
  if (!time.isBefore(LocalTime.of(8, 0)) &&
      !time.isAfter(LocalTime.of(10, 0))) {
    return true;
  }

  // Afternoon peak: 1 PM – 2 PM
  if (!time.isBefore(LocalTime.of(13, 0)) &&
      !time.isAfter(LocalTime.of(14, 0))) {
    return true;
  }

  // Evening peak: 7 PM – 9 PM
  if (!time.isBefore(LocalTime.of(19, 0)) &&
      !time.isAfter(LocalTime.of(21, 0))) {
    return true;
  }

  return false;
}

  
}





