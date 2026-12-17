package com.pandafood.dto.osm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OverpassElement {
    private String type;
    private Long id;
    private Double lat;
    private Double lon;
    private ElementCenter center;
    private Map<String, String> tags;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ElementCenter {
        private Double lat;
        private Double lon;
    }

    public Double getEffectiveLat() {
        if (lat != null) return lat;
        if (center != null) return center.getLat();
        return null;
    }

    public Double getEffectiveLon() {
        if (lon != null) return lon;
        if (center != null) return center.getLon();
        return null;
    }
}
