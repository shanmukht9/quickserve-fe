package com.quickserve.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class HomepageSkeleton {

    private final String city;
    private final List<Section> sections;
    private final List<String> bannerIds;
    private final List<String> mostBookedIds;

    @JsonCreator
    public HomepageSkeleton(
            @JsonProperty("city")         String city,
            @JsonProperty("sections")     List<Section> sections,
            @JsonProperty("bannerIds")    List<String> bannerIds,
            @JsonProperty("mostBookedIds") List<String> mostBookedIds) {
        this.city = city;
        this.sections = sections;
        this.bannerIds = bannerIds;
        this.mostBookedIds = mostBookedIds;
    }

    public String getCity() { return city; }
    public List<Section> getSections() { return sections; }
    public List<String> getBannerIds() { return bannerIds; }
    public List<String> getMostBookedIds() { return mostBookedIds; }
}
