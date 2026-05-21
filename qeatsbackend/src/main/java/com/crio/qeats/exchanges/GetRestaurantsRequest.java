/*
 *
 *  * Copyright (c) Crio.Do 2019. All rights reserved
 *
 */

package com.crio.qeats.exchanges;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class GetRestaurantsRequest {

  @NotNull
  @Min(-90)
  @Max(90)
  private Double latitude;

  @NotNull
  @Min(-180)
  @Max(180)
  private Double longitude;

  // Optional query parameter
  private String searchFor;

  // No-args constructor
  public GetRestaurantsRequest() {
  }

  // All-args constructor
  public GetRestaurantsRequest(Double latitude, Double longitude, String searchFor) {
    this.latitude = latitude;
    this.longitude = longitude;
    this.searchFor = searchFor;
  }
  public GetRestaurantsRequest(Double latitude, Double longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
    this.searchFor = null;
  }

  // Getter and Setter for latitude
  public Double getLatitude() {
    return latitude;
  }

  public void setLatitude(Double latitude) {
    this.latitude = latitude;
  }

  // Getter and Setter for longitude
  public Double getLongitude() {
    return longitude;
  }

  public void setLongitude(Double longitude) {
    this.longitude = longitude;
  }

  // Getter and Setter for searchFor
  public String getSearchFor() {
    return searchFor;
  }

  public void setSearchFor(String searchFor) {
    this.searchFor = searchFor;
  }
}



