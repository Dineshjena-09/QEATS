/*
 *
 *  * Copyright (c) Crio.Do 2019. All rights reserved
 *
 */

package com.crio.qeats.repositoryservices;

import ch.hsr.geohash.GeoHash;
import com.crio.qeats.dto.Restaurant;
import com.crio.qeats.globals.GlobalConstants;
import com.crio.qeats.models.RestaurantEntity;
import com.crio.qeats.repositories.RestaurantRepository;
import com.crio.qeats.utils.GeoUtils;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Provider;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Service
public class RestaurantRepositoryServiceImpl implements RestaurantRepositoryService {

  @Autowired
  private MongoTemplate mongoTemplate;

  @Autowired
  private Provider<ModelMapper> modelMapperProvider;
  @Autowired
private RestaurantRepository restaurantRepository;

  /**
   * Checks if restaurant is open at the given time.
   */
  private boolean isOpenNow(LocalTime time, RestaurantEntity res) {
    LocalTime openingTime = LocalTime.parse(res.getOpensAt());
    LocalTime closingTime = LocalTime.parse(res.getClosesAt());

    return time.isAfter(openingTime) && time.isBefore(closingTime);
  }

  /**
   * Fetches all restaurants close by a location within serving radius and open at current time.
   */
  @Override
public List<Restaurant> findAllRestaurantsCloseBy(
    Double latitude,
    Double longitude,
    LocalTime currentTime,
    Double servingRadiusInKms) {

  
  List<RestaurantEntity> restaurantEntities = restaurantRepository.findAll();

  List<Restaurant> result = new ArrayList<>();
  ModelMapper modelMapper = modelMapperProvider.get();

  for (RestaurantEntity entity : restaurantEntities) {
    if (isRestaurantCloseByAndOpen(
        entity,
        currentTime,
        latitude,
        longitude,
        servingRadiusInKms)) {

      result.add(modelMapper.map(entity, Restaurant.class));
    }
  }

  return result;
}

  /**
   * Utility method to check if a restaurant is nearby and open.
   */
  private boolean isRestaurantCloseByAndOpen(
      RestaurantEntity restaurantEntity,
      LocalTime currentTime,
      Double latitude,
      Double longitude,
      Double servingRadiusInKms) {

    if (!isOpenNow(currentTime, restaurantEntity)) {
      return false;
    }

    return GeoUtils.findDistanceInKm(
        latitude,
        longitude,
        restaurantEntity.getLatitude(),
        restaurantEntity.getLongitude()
    ) < servingRadiusInKms;
  }
}
